package com.iheart.sbtPlaySwagger

import java.io.File

import sbt.Keys._
import sbt._
import sbtcompat.PluginCompat._

private[sbtPlaySwagger] object SwaggerRunner {
  def classpath: Def.Initialize[Task[Seq[File]]] = Def.task {
    implicit val conv: xsbti.FileConverter = fileConverter.value
    toFiles((Runtime / fullClasspath).value)
  }

  def run(runner: ScalaRun, mainClass: String, classpath: Seq[File], args: Seq[String], log: Logger): Unit =
    runner.run(mainClass, classpath, args, log).get
}
