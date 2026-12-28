import org.scalajs.jsenv.nodejs.NodeJSEnv
import sbtunidoc.ScalaUnidocPlugin

ThisBuild / description :=
  "Generate QR codes in Scala, on the JVM and in the browser."

ThisBuild / homepage := Some(uri("https://github.com/SgtSwagrid/qr4s"))

ThisBuild / organization         := "com.alecdorrington"
ThisBuild / organizationName     := "SgtSwagrid"
ThisBuild / organizationHomepage := Some(uri("https://github.com/SgtSwagrid"))

// Still in beta: anything may change between minor versions until 1.0.0.
ThisBuild / versionScheme := Some("early-semver")

ThisBuild / licenses :=
  List("MIT" -> uri("https://opensource.org/licenses/MIT"))

ThisBuild / developers := List(Developer(
  id = "SgtSwagrid",
  name = "Alec Dorrington",
  email = "alecdorrington@gmail.com",
  url = uri("https://github.com/SgtSwagrid"),
))

// Every project is named after the library so as not to clash with the
// projects of a build that includes this one by reference.

val scala3 = "3.9.0"

ThisBuild / scalaVersion := scala3

ThisBuild / scalacOptions ++= Seq(
  "-explain",
  "-explain-types",
  "-explain-cyclic",
)

// Whatever is compiled to JavaScript runs in the Node.js that sbt downloads
// itself (see `ManagedNode`), never in one on the `PATH`.
ThisBuild / jsEnv := Def.uncached {
  val node = ManagedNode.nodeExecutable.value.getAbsolutePath
  NodeJSEnv(NodeJSEnv.Config().withExecutable(node))
}

// The matrix's sources sit in their packages' directories rather than under a
// package prefix, as IntelliJ never gives one to the sources the JVM and JS
// share.
lazy val qr4s = projectMatrix
  .in(file("."))
  .settings(
    name := "qr4s",

    // A matrix resolves sources against the working directory, which is not
    // this build's base when another build includes it by reference.
    sourceDirectory := (ThisBuild / baseDirectory).value / "src",
    Dependencies.munit,
  )
  // ZXing is JVM only.
  .jvmPlatform(
    scalaVersions = Seq(scala3),
    axisValues = Nil,
    configure = _.settings(Dependencies.zxing),
  )
  .jsPlatform(scalaVersions = Seq(scala3))

// The Laminar component, for Scala.js alone, kept apart so that the core has
// no dependencies.
lazy val qr4sLaminar = project
  .in(file("laminar"))
  .enablePlugins(ScalaJSPlugin)
  .dependsOn(qr4s.js(scala3))
  .settings(
    name := "qr4s-laminar",
    Dependencies.laminar,
    Dependencies.munit,
  )

lazy val qr4sRoot = project
  .in(file("."))
  .enablePlugins(ScalaUnidocPlugin)
  .aggregate(qr4s.projectRefs *)
  .aggregate(qr4sLaminar)
  .settings(
    publish / skip := true,

    // The root shares the matrix's directory, so must not build its sources.
    Compile / unmanagedSourceDirectories   := Nil,
    Test / unmanagedSourceDirectories      := Nil,
    Compile / unmanagedResourceDirectories := Nil,
    Test / unmanagedResourceDirectories    := Nil,

    // The core's JS side would only document the same sources again.
    ScalaUnidoc / unidoc / unidocProjectFilter :=
      inProjects(qr4s.jvm(scala3), qr4sLaminar),
    // sbt already names the project to Scaladoc, after its artifact, so that
    // name is replaced: an option given twice is warned of.
    ScalaUnidoc / unidoc / scalacOptions ~= { options =>
      val (before, after) = options.span(_ != "-project")
      before ++ Seq("-project", "qr4s") ++ after.drop(2)
    },
  )
