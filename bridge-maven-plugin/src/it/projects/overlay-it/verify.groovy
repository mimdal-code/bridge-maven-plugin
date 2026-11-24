def pom = new File(basedir, "pom.xml").text

assert pom.contains("<release>17</release>")