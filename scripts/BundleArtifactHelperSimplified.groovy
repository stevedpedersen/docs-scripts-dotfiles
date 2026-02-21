/*
================================================================================
  ### Bundle Artifact Helper - Simplified Edition
  
  A lightweight, self-documenting API for CPI Bundle operations.
  Fully delegates to AdvancedBundleManager and FileProcessor.
  
  This script is a thin orchestration layer that:
  - Routes operations
  - Extracts parameters  
  - Calls Java utilities
  - Formats responses
  
  All heavy lifting is done in Java for performance and maintainability.
  
================================================================================
  QUICK START: Use op=HELP for complete documentation
================================================================================
*/

import com.sap.gateway.ip.core.customdev.util.Message
import org.osgi.framework.FrameworkUtil
import org.osgi.framework.Bundle
import java.io.StringWriter
import java.io.PrintWriter
import groovy.json.JsonSlurper
import com.ilcd.iflow.common.AdvancedBundleManager as ABM
import com.ilcd.iflow.common.FileProcessor as FP
import com.ilcd.iflow.common.X

// Try to load optional classes
try {
    Class.forName("com.ilcd.java.DocumentStructureDefinition.ExcelApp")
} catch (ClassNotFoundException e) {
    // ExcelApp not available - EDMX_TO_EXCEL will fail gracefully
}

/* =====================================================================
   OPERATION REGISTRY
   ===================================================================== */

def getOperationRegistry() {
    return [
        // Discovery & Metadata
        "HELP": [
            description: "Returns detailed operation reference documentation",
            params: ["format": "json|text (default: json)"],
            category: "Discovery & Metadata"
        ],
        "LIST_OPS": [
            description: "Returns list of all operation names",
            params: [:],
            category: "Discovery & Metadata"
        ],
        "LIST_BUNDLES": [
            description: "List bundles with metadata, optionally filtered by type",
            params: ["bundleType": "Filter (IntegrationFlow, ScriptCollection, etc.)", "format": "json|table"],
            category: "Discovery & Metadata"
        ],
        "GET_BUNDLE_INFO": [
            description: "Get detailed metadata for a specific bundle",
            params: ["targetBundle": "Bundle name or ID (required)"],
            category: "Discovery & Metadata"
        ],
        "LIST_BUNDLE_TYPES": [
            description: "List all bundle types in the system",
            params: [:],
            category: "Discovery & Metadata"
        ],
        "GET_MANIFEST_VALUE": [
            description: "Get specific value from bundle manifest",
            params: ["targetBundle": "Bundle name/ID (optional)", "key": "Manifest key (required)"],
            category: "Discovery & Metadata"
        ],
        "GET_MANIFEST_MAP": [
            description: "Get complete manifest as JSON map",
            params: ["targetBundle": "Bundle name/ID (optional)"],
            category: "Discovery & Metadata"
        ],
        
        // Cross-Bundle Operations
        "LIST_SCRIPTS_FROM_BUNDLE": [
            description: "List scripts in a specific bundle",
            params: ["targetBundle": "Bundle name or ID (required)"],
            category: "Cross-Bundle Operations"
        ],
        "READ_SCRIPT_FROM_BUNDLE": [
            description: "Read script content from a specific bundle",
            params: ["targetBundle": "Bundle name/ID (required)", "scriptName": "Script stem", "scriptPath": "Exact path"],
            category: "Cross-Bundle Operations"
        ],
        "LIST_IFLOWS_FROM_BUNDLE": [
            description: "List iFlows in a specific bundle",
            params: ["targetBundle": "Bundle name or ID (required)"],
            category: "Cross-Bundle Operations"
        ],
        "READ_IFLOW_FROM_BUNDLE": [
            description: "Read iFlow XML from a specific bundle",
            params: ["targetBundle": "Bundle name/ID (required)", "iflowName": "iFlow name hint"],
            category: "Cross-Bundle Operations"
        ],
        
        // Current Bundle Operations
        "LIST_IFLOWS": [
            description: "List iFlows in current/specified bundle",
            params: ["iflow": "Target bundle (optional)"],
            category: "Current Bundle Operations"
        ],
        "LIST_SCRIPTS": [
            description: "List scripts in current/specified bundle",
            params: ["iflow": "Target bundle (optional)"],
            category: "Current Bundle Operations"
        ],
        "READ_MANIFEST": [
            description: "Read MANIFEST.MF as text",
            params: ["iflow": "Target bundle (optional)"],
            category: "Current Bundle Operations"
        ],
        "READ_IFLOW_XML": [
            description: "Read iFlow XML content",
            params: ["iflow": "Target bundle (optional)", "iflowName": "Name hint"],
            category: "Current Bundle Operations"
        ],
        "READ_SCRIPT_TEXT": [
            description: "Read script content",
            params: ["iflow": "Target bundle (optional)", "scriptName": "Script stem", "scriptPath": "Exact path"],
            category: "Current Bundle Operations"
        ],
        "EXECUTE_GROOVY": [
            description: "Execute a Groovy script",
            params: ["iflow": "Target bundle (optional)", "scriptName": "Script name", "groovyArgsJson": "JSON args"],
            category: "Current Bundle Operations"
        ],
        "READ_ENTRY_IN_BUNDLE": [
            description: "Read raw entry from bundle JAR",
            params: ["iflow": "Target bundle (optional)", "bundleEntryPath": "Entry path (required)"],
            category: "Current Bundle Operations"
        ],
        "LIST_TREE": [
            description: "List complete directory tree",
            params: ["iflow": "Target bundle (optional)"],
            category: "Current Bundle Operations"
        ],
        "READ_CONTENTMOD_PROPS_HDRS": [
            description: "Extract properties/headers from Content Modifiers",
            params: ["iflow": "Target bundle (optional)", "format": "map|table"],
            category: "Current Bundle Operations"
        ],
        
        // Mapping & XSD Operations  
        "LIST_MAPPINGS": [
            description: "List mapping files",
            params: ["iflow": "Target bundle (optional)"],
            category: "Mapping & XSD Operations"
        ],
        "READ_MAPPING": [
            description: "Read mapping file",
            params: ["iflow": "Target bundle (optional)", "mappingPath": "Exact path", "mappingName": "File stem"],
            category: "Mapping & XSD Operations"
        ],
        "LIST_XSDS": [
            description: "List XSD files",
            params: ["iflow": "Target bundle (optional)"],
            category: "Mapping & XSD Operations"
        ],
        "READ_XSD": [
            description: "Read XSD file",
            params: ["iflow": "Target bundle (optional)", "xsdPath": "Exact path", "xsdName": "File stem"],
            category: "Mapping & XSD Operations"
        ],
        "LIST_EDMX": [
            description: "List EDMX files",
            params: ["iflow": "Target bundle (optional)"],
            category: "Mapping & XSD Operations"
        ],
        "READ_EDMX": [
            description: "Read EDMX file",
            params: ["iflow": "Target bundle (optional)", "edmxName": "File stem"],
            category: "Mapping & XSD Operations"
        ],
        "EDMX_TO_EXCEL": [
            description: "Convert EDMX to Excel workbook",
            params: ["iflow": "Target bundle (optional)", "edmxName": "File stem", "edmxDetails": "Map"],
            category: "Mapping & XSD Operations"
        ],
        
        // Library & Deployment
        "LIST_LIBS": [
            description: "List library JARs",
            params: ["iflow": "Target bundle (optional)"],
            category: "Library & Deployment"
        ],
        "READ_LIB": [
            description: "Read library JAR",
            params: ["iflow": "Target bundle (optional)", "libPath": "Exact path", "libName": "File stem"],
            category: "Library & Deployment"
        ],
        "LIST_BLUEPRINTS": [
            description: "List OSGi blueprint XMLs",
            params: ["iflow": "Target bundle (optional)"],
            category: "Library & Deployment"
        ],
        "READ_BLUEPRINT": [
            description: "Read blueprint XML",
            params: ["iflow": "Target bundle (optional)", "blueprintPath": "Exact path", "blueprintName": "File stem"],
            category: "Library & Deployment"
        ],
        "LIST_DEPLOYMENT": [
            description: "List deployment descriptor files",
            params: ["iflow": "Target bundle (optional)"],
            category: "Library & Deployment"
        ],
        "READ_QUEUE_DEFINITIONS": [
            description: "Read queueDefinitions.json",
            params: ["iflow": "Target bundle (optional)"],
            category: "Library & Deployment"
        ],
        
        // Parameters & Configuration
        "READ_PARAMETERS": [
            description: "Read parameters.prop",
            params: ["iflow": "Target bundle (optional)"],
            category: "Parameters & Configuration"
        ],
        "READ_PARAMETERS_DEF": [
            description: "Read parameters.propdef",
            params: ["iflow": "Target bundle (optional)"],
            category: "Parameters & Configuration"
        ],
        "READ_METAINFO": [
            description: "Read metainfo.prop",
            params: ["iflow": "Target bundle (optional)"],
            category: "Parameters & Configuration"
        ],
        "READ_PROJECT": [
            description: "Read .project file",
            params: ["iflow": "Target bundle (optional)"],
            category: "Parameters & Configuration"
        ],
        
        // Download Operations
        "DOWNLOAD_BUNDLE": [
            description: "Download complete bundle JAR",
            params: ["targetBundle": "Bundle name/ID (optional)"],
            category: "Download Operations"
        ],
        "CREATE_BUNDLE_ZIP": [
            description: "Create ZIP from bundle",
            params: ["targetBundle": "Bundle name/ID (required)"],
            category: "Download Operations"
        ],
        
        // File Operations
        "READ_FILE": [
            description: "Read file by path or name+suffix",
            params: ["iflow": "Target bundle (optional)", "path": "Exact path", "name": "File stem", "suffix": "Extension"],
            category: "File Operations"
        ],
        "LIST_ARTIFACTS_BY_TYPE": [
            description: "List artifacts by type",
            params: ["artifactType": "Type filter"],
            category: "File Operations"
        ]
    ]
}

def List getOps() {
    return getOperationRegistry().keySet().sort()
}

/* =====================================================================
   MAIN ENTRY POINTS
   ===================================================================== */

def Message setOpsList(Message msg) {
    msg.setProperty("opsList", getOps().join(","))
    return msg
}

def Message processData(Message message) {
    def hdrs = message.getHeaders()
    def prop = message.getProperties()
    def mpl = messageLogFactory.getMessageLog(message)
    
    def doMplAttach = (firstNonEmpty(prop.get("doMplAttach"), hdrs.get('doMplAttach'),"false")).toString().toBoolean()
    
    // Extract operation
    def qs = extractQueryString(hdrs)
    def op = firstNonEmpty(qs['op'], prop.get("op"), hdrs.get("op"))
    
    if (!op) throw new IllegalArgumentException("op parameter is required. Use op=HELP for documentation.")
    
    message.setProperty("op", op)
    
    // Route to appropriate handler
    if (op in ["HELP", "LIST_OPS", "LIST_BUNDLES", "LIST_BUNDLE_TYPES", "LIST_ARTIFACTS_BY_TYPE"]) {
        return handleGlobalOperation(op, message, qs, doMplAttach, mpl)
    }
    
    if (op in ["GET_BUNDLE_INFO", "GET_MANIFEST_VALUE", "GET_MANIFEST_MAP", "LIST_SCRIPTS_FROM_BUNDLE", 
               "READ_SCRIPT_FROM_BUNDLE", "LIST_IFLOWS_FROM_BUNDLE", "READ_IFLOW_FROM_BUNDLE", 
               "CREATE_BUNDLE_ZIP"]) {
        return handleCrossBundleOperation(op, message, qs, doMplAttach, mpl)
    }
    
    return handleCurrentBundleOperation(op, message, qs, doMplAttach, mpl)
}

/* =====================================================================
   GLOBAL OPERATIONS
   ===================================================================== */

def Message handleGlobalOperation(String op, Message message, Map qs, boolean doMplAttach, mpl) {
    def prop = message.getProperties()
    def hdrs = message.getHeaders()
    
    switch (op) {
        case "HELP":
            def format = firstNonEmpty(hdrs.get('format'), qs['format'], prop.get("format"), "json")
            def content = format == "text" ? generateHelpText() : generateHelpJson()
            def contentType = format == "text" ? "text/plain" : "application/json"
            attachAndReturn(message, content, contentType, op, doMplAttach, mpl)
            return message
            
        case "LIST_OPS":
            def ops = getOps()
            def content = jsonPretty([operations: ops, count: ops.size()])
            attachAndReturn(message, content, "application/json", op, doMplAttach, mpl)
            return message
            
        case "LIST_BUNDLES":
            def bundleType = firstNonEmpty(hdrs.get('bundleType'), qs['bundleType'], prop.get("bundleType"))
            def format = firstNonEmpty(hdrs.get('format'), qs['format'], prop.get("format"), "json")
            
            def bundles = bundleType ? ABM.listBundlesByType([bundleType] as String[], true) : ABM.listAllBundles()
            
            def content = (format == "table") ? formatBundleTable(bundles) : jsonPretty([bundles: bundles, count: bundles.size()])
            def contentType = (format == "table") ? "text/plain" : "application/json"
            attachAndReturn(message, content, contentType, op, doMplAttach, mpl)
            return message
            
        case "LIST_BUNDLE_TYPES":
            def types = ABM.listAllBundles().collect { it.bundleType }.unique().sort()
            def content = jsonPretty([bundleTypes: types, count: types.size()])
            attachAndReturn(message, content, "application/json", op, doMplAttach, mpl)
            return message
            
        case "LIST_ARTIFACTS_BY_TYPE":
            def artifactType = firstNonEmpty(hdrs.get('artifactType'), qs['artifactType'], prop.get("artifactType"), "all")
            def artifacts = listArtifactsByType(artifactType)
            def content = jsonPretty([type: artifactType, artifacts: artifacts, count: artifacts.size()])
            attachAndReturn(message, content, "application/json", op, doMplAttach, mpl)
            return message
    }
}

/* =====================================================================
   CROSS-BUNDLE OPERATIONS
   ===================================================================== */

def Message handleCrossBundleOperation(String op, Message message, Map qs, boolean doMplAttach, mpl) {
    def prop = message.getProperties()
    def hdrs = message.getHeaders()
    def targetBundle = firstNonEmpty(hdrs.get('targetBundle'), qs['targetBundle'], prop.get("targetBundle"))
    
    if (!targetBundle && op != "GET_MANIFEST_VALUE" && op != "GET_MANIFEST_MAP") {
        throw new IllegalArgumentException("targetBundle parameter is required for ${op}")
    }
    
    Bundle bundle = targetBundle ? ABM.findBundleByNameOrId(targetBundle.toString()) : getCurrentBundle()
    if (!bundle) throw new IllegalArgumentException("Bundle not found: ${targetBundle}")
    
    switch (op) {
        case "GET_BUNDLE_INFO":
            def metadata = ABM.getBundleMetadata(bundle, true)  // Include manifest for detailed info
            def content = jsonPretty(metadata)
            attachAndReturn(message, content, "application/json", op, doMplAttach, mpl)
            return message
            
        case "GET_MANIFEST_VALUE":
            def key = firstNonEmpty(hdrs.get('key'), qs['key'], prop.get("key"))
            if (!key) throw new IllegalArgumentException("key parameter is required")
            def value = ABM.readManifestMap(bundle).get(key.toString()) ?: ""
            message.setProperty("manifestKey", key.toString())
            message.setProperty("manifestValue", value)
            attachAndReturn(message, value, "text/plain", op, doMplAttach, mpl)
            return message
            
        case "GET_MANIFEST_MAP":
            def content = jsonPretty(ABM.readManifestMap(bundle))
            attachAndReturn(message, content, "application/json", op, doMplAttach, mpl)
            return message
            
        case "LIST_SCRIPTS_FROM_BUNDLE":
            def scripts = ABM.listScripts(bundle)
            message.setProperty("scriptCount", scripts.size())
            attachAndReturn(message, scripts.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_SCRIPT_FROM_BUNDLE":
            def scriptName = firstNonEmpty(hdrs.get('scriptName'), qs['scriptName'], prop.get("scriptName"))
            def scriptPath = firstNonEmpty(hdrs.get('scriptPath'), qs['scriptPath'], prop.get("scriptPath"))
            def scriptText = ABM.readScriptText(bundle, scriptName?.toString(), scriptPath?.toString())
            message.setProperty("scriptName", scriptName ?: scriptPath)
            attachAndReturn(message, scriptText, "text/plain", op, doMplAttach, mpl)
            return message
            
        case "LIST_IFLOWS_FROM_BUNDLE":
            def iflows = ABM.listIflows(bundle)
            message.setProperty("iflowCount", iflows.size())
            attachAndReturn(message, iflows.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_IFLOW_FROM_BUNDLE":
            def iflowName = firstNonEmpty(hdrs.get('iflowName'), qs['iflowName'], prop.get("iflowName"))
            def iflowXml = ABM.readIflowXml(bundle, iflowName?.toString())
            message.setProperty("iflowName", iflowName)
            attachAndReturn(message, iflowXml, "application/xml", op, doMplAttach, mpl)
            return message
            
        case "CREATE_BUNDLE_ZIP":
            def zipFile = ABM.createBundleZip(bundle)
            def zipBytes = zipFile.bytes
            zipFile.delete()
            message.setBody(zipBytes)
            message.setHeader("Content-Type", "application/zip")
            message.setHeader("Content-Disposition", "attachment; filename=\"${bundle.getSymbolicName()}.zip\"")
            return message
    }
}

/* =====================================================================
   CURRENT BUNDLE OPERATIONS
   ===================================================================== */

def Message handleCurrentBundleOperation(String op, Message message, Map qs, boolean doMplAttach, mpl) {
    def prop = message.getProperties()
    def hdrs = message.getHeaders()
    
    // Support both 'iflow' and 'targetBundle' parameters for bundle resolution
    def bundleParam = firstNonEmpty(
        hdrs.get('targetBundle'), qs['targetBundle'], prop.get("targetBundle"),
        hdrs.get('iflow'), qs['iflow'], prop.get("iflow")
    )
    Bundle bundle = bundleParam ? ABM.findBundleByNameOrId(bundleParam.toString()) : getCurrentBundle()
    
    if (!bundle) throw new IllegalArgumentException("Bundle not found: ${bundleParam}")
    
    message.setProperty("iflow", bundleParam ?: "current")
    
    switch (op) {
        case "LIST_IFLOWS":
            def iflows = ABM.listIflows(bundle)
            attachAndReturn(message, iflows.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "LIST_SCRIPTS":
            def scripts = ABM.listScripts(bundle)
            attachAndReturn(message, scripts.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_MANIFEST":
            def manifest = ABM.readManifest(bundle)
            attachAndReturn(message, manifest, "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_IFLOW_XML":
            def iflowName = firstNonEmpty(prop.get("iflowName"), hdrs.get("iflowName"))
            def xml = ABM.readIflowXml(bundle, iflowName?.toString())
            attachAndReturn(message, xml, "application/xml", op, doMplAttach, mpl)
            return message
            
        case "READ_SCRIPT_TEXT":
            def scriptName = firstNonEmpty(prop.get("scriptName"), hdrs.get("scriptName"))
            def scriptPath = firstNonEmpty(prop.get("scriptPath"), hdrs.get("scriptPath"))
            def scriptText = ABM.readScriptText(bundle, scriptName?.toString(), scriptPath?.toString())
            attachAndReturn(message, scriptText, "text/plain", op, doMplAttach, mpl)
            return message
            
        case "EXECUTE_GROOVY":
            def argsJson = firstNonEmpty(prop.get("groovyArgsJson"), hdrs.get("groovyArgsJson"))
            def args = argsJson ? new JsonSlurper().parseText(argsJson) : [:]
            def scriptName = firstNonEmpty(prop.get("scriptName"), hdrs.get("scriptName"))
            def scriptPath = firstNonEmpty(prop.get("scriptPath"), hdrs.get("scriptPath"))
            def scriptText = ABM.readScriptText(bundle, scriptName?.toString(), scriptPath?.toString())
            def result = new GroovyShell(new Binding(args)).evaluate(scriptText)
            def content = result == null ? "null" : String.valueOf(result)
            attachAndReturn(message, content, "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_ENTRY_IN_BUNDLE":
            def entryPath = must(message, "bundleEntryPath")
            def bytes = ABM.readEntryInBundle(bundle, entryPath)
            setBodyAuto(message, bytes, op, doMplAttach, mpl)
            return message
            
        case "LIST_TREE":
            def tree = FP.renderTree(ABM.listTree(bundle))
            attachAndReturn(message, tree, "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_CONTENTMOD_PROPS_HDRS":
            def xml = ABM.readIflowXml(bundle, null)
            def parsed = parseContentModifiers(xml)
            if (doMplAttach) {
                def (propertyList, headerList) = buildTables(parsed)
                mpl.addAttachmentAsString(op, formatTables(propertyList, headerList), "text/plain")
            }
            attachAndReturn(message, jsonPretty(parsed), "application/json", op, false, mpl)
            return message
            
        case "LIST_MAPPINGS":
            def mappings = ABM.listEntriesByPrefixes(bundle, 
                ["mapping/", "src/main/resources/mapping/"], 
                [".mmap", ".xsl", ".xslt"])
            attachAndReturn(message, mappings.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_MAPPING":
            def mappingPath = firstNonEmpty(prop.get("mappingPath"), hdrs.get("mappingPath"))
            def bytes
            if (mappingPath) {
                bytes = ABM.tryReadEntry(bundle, mappingPath.toString())
            } else {
                def mappingName = must(message, "mappingName")
                def path = ABM.pickByStem(bundle, 
                    ["mapping/", "src/main/resources/mapping/"], 
                    mappingName, 
                    [".mmap", ".xsl", ".xslt"])
                bytes = ABM.readEntryInBundle(bundle, path)
            }
            setBodyAuto(message, bytes, op, doMplAttach, mpl)
            return message
            
        case "LIST_XSDS":
            def xsds = ABM.listEntriesByPrefixes(bundle, 
                ["xsd/", "src/main/resources/xsd/"], 
                [".xsd"])
            attachAndReturn(message, xsds.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_XSD":
            def xsdPath = firstNonEmpty(prop.get("xsdPath"), hdrs.get("xsdPath"))
            def bytes
            if (xsdPath) {
                bytes = ABM.tryReadEntry(bundle, xsdPath.toString())
            } else {
                def xsdName = must(message, "xsdName")
                def path = ABM.pickByStem(bundle, 
                    ["xsd/", "src/main/resources/xsd/"], 
                    xsdName, 
                    [".xsd"])
                bytes = ABM.readEntryInBundle(bundle, path)
            }
            setBodyAuto(message, bytes, op, doMplAttach, mpl)
            return message
            
        case "LIST_EDMX":
            def edmxs = ABM.listEntriesByPrefixes(bundle, 
                ["edmx/", "src/main/resources/edmx/"], 
                [".edmx"])
            attachAndReturn(message, edmxs.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_EDMX":
            def edmxName = firstNonEmpty(prop.get("edmxName"), hdrs.get("edmxName"), qs["edmxName"])
            def path = ABM.pickByStem(bundle, ["edmx/", "src/main/resources/edmx/"], edmxName?.toString() ?: "metadata", [".edmx"])
            def bytes = ABM.readEntryInBundle(bundle, path)
            setBodyAuto(message, bytes, op, doMplAttach, mpl)
            return message
            
        case "EDMX_TO_EXCEL":
            return handleEdmxToExcel(message, bundle, doMplAttach, mpl)
            
        case "LIST_LIBS":
            def libs = ABM.listEntriesByPrefixes(bundle, 
                ["lib/", "resources/lib/", "src/main/resources/lib/"], 
                [".jar"])
            attachAndReturn(message, libs.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_LIB":
            def libPath = firstNonEmpty(prop.get("libPath"), hdrs.get("libPath"))
            def bytes
            if (libPath) {
                bytes = ABM.tryReadEntry(bundle, libPath.toString())
            } else {
                def libName = must(message, "libName")
                def path = ABM.pickByStem(bundle, 
                    ["lib/", "resources/lib/", "src/main/resources/lib/"], 
                    libName, 
                    [".jar"])
                bytes = ABM.readEntryInBundle(bundle, path)
            }
            message.setBody(bytes)
            message.setHeader("Content-Type", "application/java-archive")
            return message
            
        case "READ_PARAMETERS":
            def path = ABM.pickFirstExisting(bundle, 
                ["parameters.prop", "resources/parameters.prop", "src/main/resources/parameters.prop"])
            if (!path) throw new FileNotFoundException("parameters.prop not found")
            def content = new String(ABM.readEntryInBundle(bundle, path), "UTF-8")
            attachAndReturn(message, content, "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_PARAMETERS_DEF":
            def path = ABM.pickFirstExisting(bundle, 
                ["parameters.propdef", "resources/parameters.propdef", "src/main/resources/parameters.propdef"])
            if (!path) throw new FileNotFoundException("parameters.propdef not found")
            def content = new String(ABM.readEntryInBundle(bundle, path), "UTF-8")
            attachAndReturn(message, content, "application/xml", op, doMplAttach, mpl)
            return message
            
        case "READ_METAINFO":
            def path = ABM.pickFirstExisting(bundle, 
                ["metainfo.prop", "src/main/resources/metainfo.prop"])
            if (!path) throw new FileNotFoundException("metainfo.prop not found")
            def content = new String(ABM.readEntryInBundle(bundle, path), "UTF-8")
            attachAndReturn(message, content, "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_PROJECT":
            def bytes = ABM.tryReadEntry(bundle, ".project")
            if (!bytes) throw new FileNotFoundException(".project not found")
            attachAndReturn(message, new String(bytes, "UTF-8"), "application/xml", op, doMplAttach, mpl)
            return message
            
        case "READ_FILE":
            def path = firstNonEmpty(prop.get("path"), hdrs.get("path"))
            if (path) {
                def bytes = ABM.tryReadEntry(bundle, path.toString())
                if (!bytes) throw new FileNotFoundException("File not found: ${path}")
                setBodyAuto(message, bytes, op, doMplAttach, mpl)
                return message
            }
            def name = firstNonEmpty(prop.get("name"), hdrs.get("name"))
            def suffix = firstNonEmpty(prop.get("suffix"), hdrs.get("suffix"))
            if (!name || !suffix) throw new IllegalArgumentException("Provide either path, or name+suffix")
            def all = ABM.listTree(bundle)
            def pick = FP.chooseBest(all, [name.toString(), name.toString() + suffix.toString()])
            if (!pick) throw new FileNotFoundException("No match for name=${name} suffix=${suffix}")
            def bytes = ABM.readEntryInBundle(bundle, pick)
            setBodyAuto(message, bytes, op, doMplAttach, mpl)
            return message
            
        case "LIST_BLUEPRINTS":
            def blueprints = ABM.listEntriesByPrefixes(bundle, 
                ["OSGI-INF/blueprint/", "src/main/resources/OSGI-INF/blueprint/"], 
                [".xml"])
            attachAndReturn(message, blueprints.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_BLUEPRINT":
            def blueprintPath = firstNonEmpty(prop.get("blueprintPath"), hdrs.get("blueprintPath"))
            def bytes
            if (blueprintPath) {
                bytes = ABM.tryReadEntry(bundle, blueprintPath.toString())
            } else {
                def blueprintName = firstNonEmpty(prop.get("blueprintName"), hdrs.get("blueprintName")) ?: "beans"
                def path = ABM.pickByStem(bundle, 
                    ["OSGI-INF/blueprint/", "src/main/resources/OSGI-INF/blueprint/"], 
                    blueprintName.toString(), 
                    [".xml"])
                bytes = ABM.readEntryInBundle(bundle, path)
            }
            attachAndReturn(message, new String(bytes, "UTF-8"), "application/xml", op, doMplAttach, mpl)
            return message
            
        case "LIST_DEPLOYMENT":
            def deployment = ABM.listEntriesByPrefixes(bundle, 
                ["META-INF/deployment/", "src/main/resources/META-INF/deployment/"], 
                [".json", ".yaml", ".yml"])
            attachAndReturn(message, deployment.join("\n"), "text/plain", op, doMplAttach, mpl)
            return message
            
        case "READ_QUEUE_DEFINITIONS":
            def path = ABM.pickFirstExisting(bundle, 
                ["META-INF/deployment/queueDefinitions.json", "src/main/resources/META-INF/deployment/queueDefinitions.json"])
            if (!path) throw new FileNotFoundException("queueDefinitions.json not found")
            def content = new String(ABM.readEntryInBundle(bundle, path), "UTF-8")
            attachAndReturn(message, content, "application/json", op, doMplAttach, mpl)
            return message
            
        case "DOWNLOAD_BUNDLE":
            def bytes = ABM.downloadBundleBytes(bundle)
            message.setBody(bytes)
            message.setHeader("Content-Type", "application/java-archive")
            message.setHeader("Content-Disposition", "attachment; filename=\"${bundle.getSymbolicName()}-${bundle.getVersion()}.jar\"")
            return message
            
        default:
            throw new IllegalArgumentException("Unsupported operation: ${op}")
    }
}

def Message getStackTrace(Message message) {
    def result
    def e = message.getProperty("CamelExceptionCaught")
    try {
        StringWriter sw = new StringWriter()
        PrintWriter pw = new PrintWriter(sw)
        e.printStackTrace(pw)
        result = sw.toString()
    } catch (Exception innerEx) {
        result = "Error generating stack trace: ${innerEx.message}"
    }
    message.setBody(result)
    message.setHeader("Content-Type", "text/plain")
    message
}

/* =====================================================================
   UTILITY METHODS
   ===================================================================== */

def getCurrentBundle() {
    return FrameworkUtil.getBundle(com.sap.gateway.ip.core.customdev.util.Message.class)
}

def extractQueryString(headers) {
    return (headers.get("CamelHttpQuery") ?: "")
        .tokenize('&')
        .collectEntries { q ->
            def parts = q.split('=', 2)
            parts.size() == 2 ? [(parts[0]): java.net.URLDecoder.decode(parts[1])] : [:]
        }
}

def attachAndReturn(message, content, contentType, op, doAttach, mpl) {
    if (doAttach) mpl.addAttachmentAsString(op, content.toString(), contentType)
    message.setBody(content)
    message.setHeader("Content-Type", contentType)
}

def setBodyAuto(message, byte[] bytes, String op, boolean doAttach, mpl) {
    if (FP.looksLikeText(bytes)) {
        def s = new String(bytes, "UTF-8")
        if (doAttach) mpl.addAttachmentAsString(op, s, "text/plain")
        message.setBody(s)
        message.setHeader("Content-Type", "text/plain")
    } else {
        message.setBody(bytes)
        message.setHeader("Content-Type", "application/octet-stream")
    }
}

def firstNonEmpty(Object... args) {
    for (def arg : args) {
        if (arg && arg.toString().trim()) return arg
    }
    return null
}

def must(message, String key) {
    def v = firstNonEmpty(message.getProperty(key), message.getHeaders().get(key))
    if (!v) throw new IllegalArgumentException("${key} parameter is required")
    return v.toString()
}

def jsonPretty(obj) {
    return groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(obj))
}

def listArtifactsByType(String type) {
    def aType = type.toUpperCase().replaceAll("_", "").replaceAll(" ", "").trim()
    aType = aType.endsWith("S") && aType.size() > 2 ? aType[0..-2] : aType
    
    switch (aType) {
        case "IFLOW":
        case "INTEGRATIONFLOW":
            return ABM.listIflows()
        case "SCRIPTCOLLECTION":
            return ABM.listScriptCollections()
        case "VALUEMAP":
        case "VALUEMAPPING":
            return ABM.listValueMappings()
        case "MESSAGEMAP":
        case "MESSAGEMAPPING":
            return ABM.listMessageMappings()
        case "API":
            return ABM.listApis()
        case "ALL":
        default:
            return ABM.listAllArtifacts()
    }
}

def formatBundleTable(List bundles) {
    def sb = new StringBuilder()
    sb.append(String.format("%-40s %-20s %-15s %-10s\n", "Symbolic Name", "Type", "Version", "State"))
    sb.append("-" * 90).append("\n")
    bundles.each { b ->
        def name = String.valueOf(b.symbolicName ?: "").take(39)
        def type = String.valueOf(b.bundleType ?: "").take(19)
        def ver = String.valueOf(b.version ?: "").take(14)
        def state = String.valueOf(b.state ?: "").take(9)
        sb.append(String.format("%-40s %-20s %-15s %-10s\n", name, type, ver, state))
    }
    return sb.toString()
}

def generateHelpText() {
    def registry = getOperationRegistry()
    def sb = new StringBuilder()
    sb.append("=" * 80).append("\n")
    sb.append("  BUNDLE ARTIFACT HELPER - OPERATIONS REFERENCE\n")
    sb.append("=" * 80).append("\n\n")
    def categories = registry.values().collect { it.category }.unique().sort()
    categories.each { category ->
        sb.append("\n").append("-" * 80).append("\n")
        sb.append("  ").append(category).append("\n")
        sb.append("-" * 80).append("\n\n")
        registry.each { op, details ->
            if (details.category == category) {
                sb.append(op).append("\n")
                sb.append("  ").append(details.description).append("\n")
                if (details.params && !details.params.isEmpty()) {
                    sb.append("  Parameters:\n")
                    details.params.each { param, desc ->
                        sb.append("    - ").append(param).append(": ").append(desc).append("\n")
                    }
                }
                sb.append("\n")
            }
        }
    }
    sb.append("\n").append("=" * 80).append("\n")
    return sb.toString()
}

def generateHelpJson() {
    def registry = getOperationRegistry()
    return jsonPretty([
        title: "Bundle Artifact Helper - Operations Reference",
        operations: registry,
        categories: registry.values().collect { it.category }.unique().sort()
    ])
}

def handleEdmxToExcel(Message message, Bundle bundle, boolean doMplAttach, mpl) {
    try {
        def ExcelApp = Class.forName("com.ilcd.java.DocumentStructureDefinition.ExcelApp")
        def edmxName = firstNonEmpty(message.getProperty("edmxName"), message.getHeaders().get("edmxName"))
        
        // List available EDMX files first
        def edmxFiles = ABM.listEntriesByPrefixes(bundle, 
            ["edmx/", "src/main/resources/edmx/"], 
            [".edmx"])
        
        if (edmxFiles.isEmpty()) {
            throw new FileNotFoundException("No EDMX files found in bundle")
        }
        
        // If no name specified, use first available
        def path = null
        if (edmxName) {
            path = ABM.pickByStem(bundle, 
                ["edmx/", "src/main/resources/edmx/"], 
                edmxName.toString(), 
                [".edmx"])
        } else {
            path = FP.chooseBest(edmxFiles, ["metadata", "schema"])
            if (!path) path = edmxFiles[0]
        }
        
        def edmx = ABM.readEntryInBundle(bundle, path)
        def edmxProps = (message.getProperty("edmxDetails") ?: [:]) as Map
        def name = edmxProps?.name ?: (edmxName ?: "edmxSchema.edmx")
        def id = edmxProps?.id ?: "EDMX"
        def apiDetails = edmxProps?.apiDetails ?: "OData Metadata File"
        def outputFile = "/home/vcap/app/data/tmp/${name.endsWith('.edmx') ? name : name + '.edmx'}".toString()
        def excelBytes
        try {
            def app = ExcelApp.getDeclaredConstructor().newInstance()
            app.edmxStreamToFile(new java.io.ByteArrayInputStream(edmx), outputFile, id, name, apiDetails)
        } finally {
            def out = new File(outputFile)
            try {
                if (out.exists() && out.isFile() && out.length() > 1000) excelBytes = out.bytes
            } catch (Exception e) {}
            try { out.delete() } catch (Exception e) {}
        }
        if (excelBytes) {
            message.setBody(excelBytes)
            message.setHeader("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            if (doMplAttach) mpl.addAttachmentAsString(name, new String(excelBytes), "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
        }
    } catch (ClassNotFoundException e) {
        throw new UnsupportedOperationException("EDMX_TO_EXCEL requires ExcelApp class which is not available")
    }
    return message
}

/* =====================================================================
   CONTENT MODIFIER PARSING (from original - kept in Groovy)
   ===================================================================== */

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
                        if (key == "propertyTable") cmod.props << entry else cmod.hdrs << entry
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
                def entry = [prop.Name, prop.Value, prop.Type, (prop.Datatype ?: '').replace('java.lang.', ''), step.cmName, proc.processName, step.stepID]
                propertyList << entry
            }
            step.hdrs.each { hdr ->
                headerList << [hdr.Name, hdr.Value, hdr.Type, hdr.Datatype, step.cmName, proc.processName, step.stepID]
            }
        }
    }
    [propertyList, headerList]
}

def formatTables(List propertyList, List headerList) {
    def norm = { List r -> (r ?: []).collect { it == null ? "" : it.toString() }.with { it.size() < 7 ? it + ([''] * (7 - it.size())) : it[0..6] } }
    def props = (propertyList ?: []).collect(norm)
    def hdrs = (headerList ?: []).collect(norm)
    def cols = [
        [title: 'Name', min: 10, max: 22, align: '-'],
        [title: 'Value', min: 18, max: 60, align: '-'],
        [title: 'Source', min: 6, max: 10, align: '-'],
        [title: 'DType', min: 5, max: 8, align: '-'],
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
    def trunc = { String s, int w -> !s ? "" : (s.size() <= w ? s : (w <= 1 ? s[0..0] : s[0..(w - 2)] + '…')) }
    def fmtRow = { List r -> r.withIndex().collect { v, idx -> String.format("%${cols[idx].align}${widths[idx]}s", trunc(v ?: "", widths[idx])) }.join(" | ") }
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
    def titlePad = { String t -> cap + (gap * Math.max(0, totalW - 2 - t.size()).intdiv(2)) + t + (gap * (Math.max(0, totalW - 2 - t.size()) - Math.max(0, totalW - 2 - t.size()).intdiv(2))) + cap }
    return "${b2} P   R   O   P   E   R   T   I   E   S ${b2.reverse()}\n${titlePad("")}\n${propTable}\n${cap + "_" * (totalW - 2) + cap}\n\n\n\n${b2} H  •  E  •  A  •  D  •  E  •  R  •  S ${b2.reverse()}\n${titlePad("")}\n${hdrTable}\n${cap + "_" * (totalW - 2) + cap}\n"
}

