#!/usr/bin/python3
import sys
import csv
from zipfile import ZipFile
from xml.etree import ElementTree as ET


def extract_iflow_xml_from_zip(zip_path):
    """Locate and read the first .iflw file from the zip."""
    try:
        with ZipFile(zip_path, "r") as zf:
            for name in zf.namelist():
                if name.endswith(".iflw"):
                    data = zf.read(name)
                    return data.decode("utf-8")
    except Exception as e:
        raise RuntimeError(f"Failed to read zip '{zip_path}': {e}")

    raise FileNotFoundError(f"No .iflw file found in zip: {zip_path}")


def parse_content_modifiers(iflow_xml):
    """
    Python equivalent of the Groovy parseContentModifiers().

    Returns:
      [
        {
          "processName": ...,
          "processType": ...,
          "steps": [
            {
              "cmName": ...,
              "stepID": ...,
              "props": [ { "Name": "...", "Value": "...", ... }, ... ],
              "hdrs":  [ { "Name": "...", "Value": "...", ... }, ... ],
              "body":  { "size": n, "content": "..."} or None
            },
            ...
          ]
        },
        ...
      ]
    """
    root = ET.fromstring(iflow_xml)
    processes = []

    for process_node in root.iter():
        if not process_node.tag.endswith("process"):
            continue

        proc_name = process_node.attrib.get("name")
        proc_type = process_node.attrib.get("id")
        steps = []

        for call_activity in process_node.iter():
            if not call_activity.tag.endswith("callActivity"):
                continue

            step_id = call_activity.attrib.get("id")
            step_type = call_activity.attrib.get("name")
            cmod = {
                "cmName": step_type,
                "stepID": step_id,
                "props": [],
                "hdrs": [],
                "body": None,
            }

            # Look for extensionElements → ifl:property
            for ext in list(call_activity):
                if not ext.tag.endswith("extensionElements"):
                    continue

                for prop_node in list(ext):
                    if not prop_node.tag.endswith("property"):
                        continue

                    key = None
                    node_text = ""

                    # Expect <key> and <value> children
                    for child in list(prop_node):
                        local = child.tag.split("}")[-1]
                        if local == "key":
                            key = (child.text or "").strip()
                        elif local == "value":
                            node_text = child.text or ""

                    if not key:
                        continue

                    # wrapContent → store body info
                    if key == "wrapContent" and node_text:
                        encoded = node_text.encode("utf-8")
                        cmod["body"] = {
                            "size": len(encoded),
                            "content": node_text
                        }

                    # propertyTable / headerTable → parse embedded XML rows
                    if key in ("propertyTable", "headerTable") and node_text:
                        try:
                            # Wrap in a single root element for parsing
                            wrapper_root = ET.fromstring(f"<wrap>{node_text}</wrap>")
                        except ET.ParseError:
                            # Skip malformed inner XML instead of crashing
                            continue

                        for row in wrapper_root.findall(".//row"):
                            entry = {}
                            for cell in row.findall(".//cell"):
                                cell_id = cell.attrib.get("id", "")
                                if cell_id:
                                    entry[cell_id] = (cell.text or "--")
                            if not entry:
                                continue

                            if key == "propertyTable":
                                cmod["props"].append(entry)
                            else:
                                cmod["hdrs"].append(entry)

            steps.append(cmod)

        processes.append(
            {
                "processName": proc_name,
                "processType": proc_type,
                "steps": steps,
            }
        )

    return processes


def build_tables(processes):
    """
    Python equivalent of the Groovy buildTables().

    Returns:
      property_list, header_list
    where each element is a list in the form:
      [Name, Value, Source, DType, CM Name, Process, Step ID]
    """
    property_list = []
    header_list = []

    for proc in processes:
        proc_name = proc.get("processName") or ""
        for step in proc.get("steps", []):
            cm_name = step.get("cmName") or ""
            step_id = step.get("stepID") or ""

            for prop in step.get("props", []):
                entry = [
                    prop.get("Name", ""),
                    prop.get("Value", ""),
                    prop.get("Type", ""),
                    (prop.get("Datatype") or "").replace("java.lang.", ""),
                    cm_name,
                    proc_name,
                    step_id,
                ]
                property_list.append(entry)

            for hdr in step.get("hdrs", []):
                entry = [
                    hdr.get("Name", ""),
                    hdr.get("Value", ""),
                    hdr.get("Type", ""),
                    hdr.get("Datatype", ""),
                    cm_name,
                    proc_name,
                    step_id,
                ]
                header_list.append(entry)

    return property_list, header_list


def format_tables(property_list, header_list):
    """
    Rough Python port of Groovy formatTables().
    Produces a combined text block for properties and headers.
    """

    def norm(row):
        r = [("" if v is None else str(v)) for v in (row or [])]
        if len(r) < 7:
            r += [""] * (7 - len(r))
        return r[:7]

    props = [norm(r) for r in (property_list or [])]
    hdrs = [norm(r) for r in (header_list or [])]

    cols = [
        {"title": "Name",     "min": 10, "max": 22, "align": "-"},
        {"title": "Value",    "min": 18, "max": 60, "align": "-"},
        {"title": "Source",   "min": 6,  "max": 10, "align": "-"},
        {"title": "DType",    "min": 5,  "max": 8,  "align": "-"},
        {"title": "CM Name",  "min": 14, "max": 26, "align": "-"},
        {"title": "Process",  "min": 16, "max": 28, "align": "-"},
        {"title": "Step ID",  "min": 16, "max": 24, "align": "-"},
    ]

    all_rows = props + hdrs

    widths = []
    for i, col in enumerate(cols):
        title_len = len(col["title"])
        content_max = max((len(row[i]) for row in all_rows), default=0)
        width = max(col["min"], min(max(title_len, content_max), col["max"]))
        widths.append(width)

    def trunc(s, w):
        if not s:
            return ""
        if len(s) <= w:
            return s
        if w <= 1:
            return s[0]
        return s[: w - 1] + "…"

    def fmt_row(row):
        cells = []
        for idx, v in enumerate(row):
            text = trunc(v or "", widths[idx])
            cells.append(f"{text:<{widths[idx]}}")
        return " | ".join(cells)

    header = fmt_row([c["title"] for c in cols])
    sep_len = sum(widths) + 3 * (len(cols) - 1)
    sep = "-" * sep_len

    prop_rows = [fmt_row(r) for r in sorted(props, key=lambda r: (r[0] or ""))]
    hdr_rows = [fmt_row(r) for r in sorted(hdrs, key=lambda r: (r[0] or ""))]

    prop_table = header + "\n" + sep + "\n" + ("\n".join(prop_rows) if prop_rows else "")
    hdr_table = header + "\n" + ("_" * sep_len) + "\n" + ("\n".join(hdr_rows) if hdr_rows else "")

    total_w = sep_len
    cap = "∏"
    gap = " "

    def side(sym, w):
        if w <= 2:
            return cap * 2
        inner_count = max(0, int((w - 2) / max(1, len(sym))))
        return cap + (sym * inner_count) + cap

    left_width = int((total_w - 38) / 2) if total_w > 38 else total_w
    b2 = side("• ", left_width)

    def title_pad(t):
        inner_width = max(0, total_w - 2)
        space_total = max(0, inner_width - len(t))
        left = space_total // 2
        right = space_total - left
        return cap + (gap * left) + t + (gap * right) + cap

    out_lines = []
    out_lines.append(f"{b2} P   R   O   P   E   R   T   I   E   S {b2[::-1]}")
    out_lines.append(title_pad(""))
    out_lines.append(prop_table)
    out_lines.append(cap + "_" * (total_w - 2) + cap)
    out_lines.append("")
    out_lines.append("")
    out_lines.append("")
    out_lines.append("")
    out_lines.append(f"{b2} H  •  E  •  A  •  D  •  E  •  R  •  S {b2[::-1]}")
    out_lines.append(title_pad(""))
    out_lines.append(hdr_table)
    out_lines.append(cap + "_" * (total_w - 2) + cap)

    return "\n".join(out_lines)


def write_csv(property_list, header_list, out_file):
    """
    CSV output:
      Type, Name, Value, Source, DType, CM Name, Process, Step ID
    Type = 'P' for property, 'H' for header
    """
    writer = csv.writer(out_file)
    writer.writerow(["Type", "Name", "Value", "Source", "DType", "CM Name", "Process", "Step ID"])

    rows = []
    for row in property_list:
        rows.append(["P"] + row)
    for row in header_list:
        rows.append(["H"] + row)

    # Optional: sort by Name, then Type
    rows.sort(key=lambda r: (r[1] or "", r[0]))
    for r in rows:
        # Normalize row length
        while len(r) < 8:
            r.append("")
        writer.writerow(r)


def main():
    if len(sys.argv) < 2:
        print("Please specify where your iFlow zip is located as the first parameter.")
        sys.exit(1)

    zip_path = sys.argv[1]
    # Optional extra arg(s) to trigger CSV output
    csv_mode = any(arg.lower() in ("csv", "--csv", "-c") for arg in sys.argv[2:])

    try:
        iflow_xml = extract_iflow_xml_from_zip(zip_path)
    except Exception as exc:
        print(str(exc))
        sys.exit(1)

    processes = parse_content_modifiers(iflow_xml)
    property_list, header_list = build_tables(processes)

    if csv_mode:
        # CSV to stdout; caller can redirect to file
        write_csv(property_list, header_list, sys.stdout)
        return

    # Pretty table output (non-CSV mode)
    tables_block = format_tables(property_list, header_list)
    print(tables_block)

    # Property frequency map (by Name)
    property_map = {}
    for row in property_list:
        name = row[0] or "<undefined>"
        property_map[name] = property_map.get(name, 0) + 1

    if property_map:
        print("\n-----------------------")
        print("Property Map:")
        for key in sorted(property_map.keys()):
            print(f"{key} : {property_map[key]}")


if __name__ == "__main__":
    main()
