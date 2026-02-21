import groovy.util.XmlSlurper
import java.util.zip.ZipFile

def extractIflowXml(String zipPath) {
    ZipFile zipFile = new ZipFile(zipPath)
    try {
        def entry = zipFile.entries().find { it.name.endsWith(".iflw") }
        if (!entry) {
            throw new IllegalArgumentException("No .iflw file found in zip: ${zipPath}")
        }
        zipFile.getInputStream(entry).getText("UTF-8")
    } finally {
        zipFile.close()
    }
}

def parseContentModifiersFromZip(String zipPath) {
    def body = extractIflowXml(zipPath)
    parseContentModifiers(body)
}

def parseContentModifiers(String body) {
    def slurp = new groovy.util.XmlSlurper(false, false)
    def iflowXml = slurp.parseText(body)
    def processes = []
    iflowXml.'bpmn2:process'.each { processNode ->
        def procName = processNode.@name?.toString()
        def procType = processNode.@id?.toString()
        def steps = []
        processNode.'bpmn2:callActivity'.each { callActivityNode ->
            def stepID = callActivityNode.@id?.toString()
            def stepType = callActivityNode.@name?.toString()
            def cmod = [cmName: stepType, stepID: stepID, props: [], hdrs: [], body: null]
            callActivityNode.'bpmn2:extensionElements'.'ifl:property'.each { propertyNode ->
                def key = propertyNode.key?.text()
                def nodeText = propertyNode.value?.text() ?: ""
                if (key == "wrapContent" && nodeText) {
                    cmod.body = [size: nodeText.getBytes("UTF-8").length, content: nodeText]
                }
                if (key in ["propertyTable", "headerTable"] && nodeText) {
                    def wrapper = slurp.parseText("<wrap>${nodeText}</wrap>")
                    wrapper.row.each { row ->
                        def entry = [:]
                        row.cell.each { cell ->
                            def id = cell.@id?.toString() ?: ""
                            if (id) entry[id] = cell.text() ?: "--"
                        }
                        if (key == "propertyTable") {
                            cmod.props << entry
                        } else {
                            cmod.hdrs << entry
                        }
                    }
                }
            }
            steps << cmod
        }
        processes << [processName: procName, processType: procType, steps: steps]
    }
    return processes
}

def buildTables(List processes) {
    def propertyList = []
    def headerList = []
    processes.each { proc ->
        proc.steps.each { step ->
            step.props.each { prop ->
                def entry = [
                    prop.Name,
                    prop.Value,
                    prop.Type,
                    (prop.Datatype ?: '').replace('java.lang.', ''),
                    step.cmName,
                    proc.processName,
                    step.stepID
                ]
                propertyList << entry
            }
            step.hdrs.each { hdr ->
                headerList << [
                    hdr.Name,
                    hdr.Value,
                    hdr.Type,
                    hdr.Datatype,
                    step.cmName,
                    proc.processName,
                    step.stepID
                ]
            }
        }
    }
    [propertyList, headerList]
}

def formatTables(List propertyList, List headerList) {
    def norm = { List r ->
        (r ?: []).collect { it == null ? "" : it.toString() }
               .with {
                   it.size() < 7 ? it + ([''] * (7 - it.size())) : it[0..6]
               }
    }
    def props = (propertyList ?: []).collect(norm)
    def hdrs = (headerList ?: []).collect(norm)
    def cols = [
        [title: 'Name',    min: 10, max: 22, align: '-'],
        [title: 'Value',   min: 18, max: 60, align: '-'],
        [title: 'Source',  min: 6,  max: 10, align: '-'],
        [title: 'DType',   min: 5,  max: 8,  align: '-'],
        [title: 'CM Name', min: 14, max: 26, align: '-'],
        [title: 'Process', min: 16, max: 28, align: '-'],
        [title: 'Step ID', min: 16, max: 24, align: '-']
    ]
    def allRows = props + hdrs
    def widths = (0..<cols.size()).collect { i ->
        def titleLen = cols[i].title.size()
        def contentMax = allRows.collect { it[i]?.size() ?: 0 }.max() ?: 0
        Math.max(cols[i].min, Math.min(Math.max(titleLen, contentMax), cols[i].max))
    }
    def trunc = { String s, int w ->
        !s ? "" : (s.size() <= w ? s : (w <= 1 ? s[0..0] : s[0..(w - 2)] + '…'))
    }
    def fmtRow = { List r ->
        r.withIndex()
         .collect { v, idx ->
             String.format("%${cols[idx].align}${widths[idx]}s", trunc(v ?: "", widths[idx]))
         }
         .join(" | ")
    }
    def header = fmtRow(cols.collect { it.title })
    def sep = "-" * (widths.sum() + (3 * (cols.size() - 1)))
    def propRows = props.sort { (it[0] ?: '') <=> (it[0] ?: '') }.collect(fmtRow)
    def hdrRows = hdrs.sort { (it[0] ?: '') <=> (it[0] ?: '') }.collect(fmtRow)
    def propTable = header + "\n" + sep + "\n" + (propRows ? propRows.join("\n") : "")
    def hdrTable = header + "\n" + ("_" * sep.size()) + "\n" + (hdrRows ? hdrRows.join("\n") : "")
    def totalW = sep.size()
    def cap = "∏", gap = " "
    def side = { sym, w -> cap + (sym * ((w - 2) / 2)) + cap }
    def b2 = side("• ", ((totalW - 38) / 2).toInteger())
    def titlePad = { String t ->
        def inner = Math.max(0, totalW - 2 - t.size())
        def left = inner.intdiv(2)
        def right = inner - left
        cap + (gap * left) + t + (gap * right) + cap
    }
    return "${b2} P   R   O   P   E   R   T   I   E   S ${b2.reverse()}\n" +
           "${titlePad("")}\n" +
           "${propTable}\n" +
           "${cap + "_" * (totalW - 2) + cap}\n\n\n\n" +
           "${b2} H  •  E  •  A  •  D  •  E  •  R  •  S ${b2.reverse()}\n" +
           "${titlePad("")}\n" +
           "${hdrTable}\n" +
           "${cap + "_" * (totalW - 2) + cap}\n"
}

// Example usage from a Groovy script/CLI:
//
// def processes = parseContentModifiersFromZip(args[0])
// def (propList, hdrList) = buildTables(processes)
// println formatTables(propList, hdrList)


// def parseContentModifiers(String body) {
//     def slurp = new groovy.util.XmlSlurper(false, false)
//     def iflowXml = slurp.parseText(body)
//     def processes = []
//     iflowXml.'bpmn2:process'.each { processNode ->
//         def procName = processNode.@name?.toString()
//         def procType = processNode.@id?.toString()
//         def steps = []
//         processNode.'bpmn2:callActivity'.each { callActivityNode ->
//             def stepID = callActivityNode.@id?.toString()
//             def stepType = callActivityNode.@name?.toString()
//             def cmod = [cmName: stepType, stepID: stepID, props: [], hdrs: [], body: null]
//             callActivityNode.'bpmn2:extensionElements'.'ifl:property'.each { propertyNode ->
//                 def key = propertyNode.key?.text()
//                 def nodeText = propertyNode.value?.text() ?: ""
//                 if (key == "wrapContent" && nodeText) {
//                     cmod.body = [size: nodeText.getBytes("UTF-8").length, content: nodeText]
//                 }
//                 if (key in ["propertyTable", "headerTable"] && nodeText) {
//                     def wrapper = slurp.parseText("<wrap>${nodeText}</wrap>")
//                     wrapper.row.each { row ->
//                         def entry = [:]
//                         row.cell.each { cell ->
//                             def id = cell.@id?.toString() ?: ""
//                             if (id) entry[id] = cell.text() ?: "--"
//                         }
//                         if (key == "propertyTable") cmod.props << entry else cmod.hdrs << entry
//                     }
//                 }
//             }
//             steps << cmod
//         }
//         processes << [processName: procName, processType: procType, steps: steps]
//     }
//     return processes
// }

// def buildTables(List processes) {
//     def propertyList = []
//     def headerList = []
//     processes.each { proc ->
//         proc.steps.each { step ->
//             step.props.each { prop ->
//                 def entry = [prop.Name, prop.Value, prop.Type, (prop.Datatype ?: '').replace('java.lang.', ''), step.cmName, proc.processName, step.stepID]
//                 propertyList << entry
//             }
//             step.hdrs.each { hdr ->
//                 headerList << [hdr.Name, hdr.Value, hdr.Type, hdr.Datatype, step.cmName, proc.processName, step.stepID]
//             }
//         }
//     }
//     [propertyList, headerList]
// }

// def formatTables(List propertyList, List headerList) {
//     def norm = { List r -> (r ?: []).collect { it == null ? "" : it.toString() }.with { it.size() < 7 ? it + ([''] * (7 - it.size())) : it[0..6] } }
//     def props = (propertyList ?: []).collect(norm)
//     def hdrs = (headerList ?: []).collect(norm)
//     def cols = [
//         [title: 'Name', min: 10, max: 22, align: '-'],
//         [title: 'Value', min: 18, max: 60, align: '-'],
//         [title: 'Source', min: 6, max: 10, align: '-'],
//         [title: 'DType', min: 5, max: 8, align: '-'],
//         [title: 'CM Name', min: 14, max: 26, align: '-'],
//         [title: 'Process', min: 16, max: 28, align: '-'],
//         [title: 'Step ID', min: 16, max: 24, align: '-']
//     ]
//     def allRows = props + hdrs
//     def widths = (0..<cols.size()).collect { i ->
//         def titleLen = cols[i].title.size()
//         def contentMax = allRows.collect { it[i]?.size() ?: 0 }.max() ?: 0
//         Math.max(cols[i].min, Math.min(Math.max(titleLen, contentMax), cols[i].max))
//     }
//     def trunc = { String s, int w -> !s ? "" : (s.size() <= w ? s : (w <= 1 ? s[0..0] : s[0..(w - 2)] + '…')) }
//     def fmtRow = { List r -> r.withIndex().collect { v, idx -> String.format("%${cols[idx].align}${widths[idx]}s", trunc(v ?: "", widths[idx])) }.join(" | ") }
//     def header = fmtRow(cols.collect { it.title })
//     def sep = "-" * (widths.sum() + (3 * (cols.size() - 1)))
//     def propRows = props.sort { (it[0] ?: '') <=> (it[0] ?: '') }.collect(fmtRow)
//     def hdrRows = hdrs.sort { (it[0] ?: '') <=> (it[0] ?: '') }.collect(fmtRow)
//     def propTable = header + "\n" + sep + "\n" + (propRows ? propRows.join("\n") : "")
//     def hdrTable = header + "\n" + ("_" * sep.size()) + "\n" + (hdrRows ? hdrRows.join("\n") : "")
//     def totalW = sep.size()
//     def cap = "∏", gap = " "
//     def side = { sym, w -> cap + (sym * ((w - 2) / 2)) + cap }
//     def b2 = side("• ", ((totalW - 38) / 2).toInteger())
//     def titlePad = { String t -> cap + (gap * Math.max(0, totalW - 2 - t.size()).intdiv(2)) + t + (gap * (Math.max(0, totalW - 2 - t.size()) - Math.max(0, totalW - 2 - t.size()).intdiv(2))) + cap }
//     return "${b2} P   R   O   P   E   R   T   I   E   S ${b2.reverse()}\n${titlePad("")}\n${propTable}\n${cap + "_" * (totalW - 2) + cap}\n\n\n\n${b2} H  •  E  •  A  •  D  •  E  •  R  •  S ${b2.reverse()}\n${titlePad("")}\n${hdrTable}\n${cap + "_" * (totalW - 2) + cap}\n"
// }
