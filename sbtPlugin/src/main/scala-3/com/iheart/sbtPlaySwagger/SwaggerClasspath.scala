package com.iheart.sbtPlaySwagger

import java.io.File
import java.nio.file.Path

import sbt.Keys.*
import sbt.*

private[sbtPlaySwagger] object SwaggerClasspath {

  /**
   * Classpath of the application, in the form expected by `ScalaRun#run`.
   *
   * `Runtime / fullClasspath` can't be used here. In sbt 2 it contains the packaged jar of the project, which includes
   * the generated swagger file, so the `swagger` task would end up waiting for itself.
   */
  val application: Def.Initialize[Task[Seq[Path]]] = Def.task {
    val converter = fileConverter.value
    val ownProducts = (Compile / products).value.map(_.toPath)
    val dependencyProjects = exportedProducts.all(
      ScopeFilter(inDependencies(ThisProject, includeRoot = false), inConfigurations(Compile))
    ).value.flatten
    val libraries = (Runtime / externalDependencyClasspath).value
    ownProducts ++ (dependencyProjects ++ libraries).map(entry => converter.toPath(entry.data))
  }

  def fromFiles(files: Seq[File]): Seq[Path] = files.map(_.toPath)
}
