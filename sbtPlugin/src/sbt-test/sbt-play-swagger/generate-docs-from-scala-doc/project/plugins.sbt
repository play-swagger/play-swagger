update / logLevel := sbt.Level.Warn

val playVersion = if (sys.props.get("scripted.sbt2").contains("true")) "3.1.0-M9" else "3.0.0"
val pluginVersion = sys.props.getOrElse("plugin.version", sys.error("Set -Dplugin.version via scriptedLaunchOpts"))

addSbtPlugin("com.github.sbt" % "sbt-native-packager" % "1.13.0")
addSbtPlugin("org.playframework" % "sbt-plugin" % playVersion)
addSbtPlugin("io.github.play-swagger" % "sbt-play-swagger" % pluginVersion)

libraryDependencies += "io.spray" %% "spray-json" % "1.3.6"
