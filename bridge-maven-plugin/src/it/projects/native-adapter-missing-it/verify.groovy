def buildLog = new File(basedir, "build.log").text

assert buildLog.contains("No native adapter found for namespace: unknown")
assert buildLog.contains("BUILD FAILURE")