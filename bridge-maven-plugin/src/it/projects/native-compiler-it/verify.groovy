def buildLog = new File(basedir, "build.log").text

assert buildLog.contains("Compiling")
assert buildLog.contains("BUILD SUCCESS")