def assemblyFile = new File(basedir, "target/assembly-bridge-it-1.0.0-SNAPSHOT-jar-with-dependencies.jar")

assert assemblyFile.exists() : "Assembly jar was not created: ${assemblyFile}"

def log = new File(basedir, "build.log").text

assert log.contains("Processing: src/main/bridge/assembly.yaml") : "Bridge did not process assembly.yaml"
assert log.contains("Target: org.apache.maven.plugins:maven-assembly-plugin:3.7.1:single") : "Bridge did not resolve Assembly target"