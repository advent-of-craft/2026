ThisBuild / scalaVersion := "3.10.1"
ThisBuild / version := "1.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "elf-payroll",
    libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test
  )
