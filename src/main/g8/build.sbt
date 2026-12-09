import Dependencies._

ThisBuild / organization := "$organisation$"
ThisBuild / version := "$version$"
ThisBuild / scalaVersion      := "$scalaVersion$"
ThisBuild / fork              := true
ThisBuild / scalacOptions     += "-Wunused:imports"
ThisBuild / semanticdbEnabled := true
ThisBuild / semanticdbVersion := scalafixSemanticdb.revision

def settingsApp = Seq(
  name := "$name$",
  Compile / run / mainClass := Option("$package$.MainApp"),
  testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework"),
  libraryDependencies ++= Seq(
    zioHttp, 
    zioTest, 
    zioTestSBT, 
    zioTestMagnolia
  ),
)

def settingsDocker = Seq(
  Docker / version          := version.value,
  dockerBaseImage    := "eclipse-temurin:21-jre",
)

lazy val root = (project in file("."))
  .enablePlugins(JavaAppPackaging)
  .settings(settingsApp)
  .settings(settingsDocker)

addCommandAlias("fmt", "scalafmt; Test / scalafmt; sFix;")
addCommandAlias("fmtCheck", "scalafmtCheck; Test / scalafmtCheck; sFixCheck")
addCommandAlias("sFix", "scalafix OrganizeImports; Test / scalafix OrganizeImports")
addCommandAlias("sFixCheck", "scalafix --check OrganizeImports; Test / scalafix --check OrganizeImports")
