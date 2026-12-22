package com.iheart.playSwagger

import java.io.File
import java.net.URLClassLoader
import java.nio.file.Files
import java.util.zip.{ZipEntry, ZipOutputStream}

import com.iheart.playSwagger.generator.ResourceReader
import org.specs2.mutable.Specification

class ResourceReaderSpec extends Specification {

  private val jar: File = {
    val file = File.createTempFile("resource-reader", ".jar")
    file.deleteOnExit()
    val out = new ZipOutputStream(Files.newOutputStream(file.toPath))
    out.putNextEntry(new ZipEntry("swagger/foo.yml"))
    out.write("content".getBytes)
    out.close()
    file
  }

  implicit val cl: ClassLoader = new URLClassLoader(Array(jar.toURI.toURL), null)

  "ResourceReader" >> {
    "find resources inside a jar using relative paths" >> {
      Seq("swagger/foo.yml", "./swagger/foo.yml", "swagger/../swagger/./foo.yml").map { path =>
        ResourceReader.find(path).isDefined && ResourceReader.read(path).get == List("content")
      } === Seq(true, true, true)
    }

    "not find missing resources" >> {
      ResourceReader.find("./swagger/bar.yml") === None
    }
  }
}
