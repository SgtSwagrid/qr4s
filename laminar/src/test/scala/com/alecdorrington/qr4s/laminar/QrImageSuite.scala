package com.alecdorrington.qr4s.laminar

import com.alecdorrington.qr4s.QrCode
import com.raquo.laminar.api.L.*
import munit.FunSuite
import org.scalajs.dom

class QrImageSuite extends FunSuite:

  private val link = "https://example.com/ab3de"

  private val code = QrCode.of(link).get

  private val label = "QR code for example.com"

  override def beforeEach(context: BeforeEach): Unit = FakeDom.install()

  test("an image is a labelled SVG image of its class, with crisp edges"):
    val image = QrImage(code, label).ref
    assertEquals(image.nodeName, "svg")
    assertEquals(image.getAttribute("role"), "img")
    assertEquals(
      image.getAttribute("aria-label"),
      label,
    )
    assertEquals(
      image.getAttribute("class"),
      QrImage.className,
    )
    assertEquals(
      image.getAttribute("shape-rendering"),
      "crispEdges",
    )

  test("an image has no size of its own, and its box holds the quiet zone"):
    val image = QrImage(code, label).ref
    assertEquals(
      image.getAttribute("viewBox"),
      code.viewBox,
    )
    assertEquals(image.getAttribute("width"), null)
    assertEquals(image.getAttribute("height"), null)
    assertEquals(image.getAttribute("style"), null)

  test("the path is dark, as the text unless given, over all the box in light"):
    val List(paper, ink) = drawn(QrImage(code, label))
    assertEquals(attributes(paper), white("#FFFFFF"))
    assertEquals(
      attributes(ink),
      Map(
        "d"    -> code.svgPath,
        "fill" -> "currentColor",
      ),
    )
    val List(tinted, navy) = drawn(QrImage(code, label, "navy", "#EEF2FF"))
    assertEquals(attributes(tinted), white("#EEF2FF"))
    assertEquals(navy.getAttribute("fill"), "navy")

  /** The attributes of a background filling the box, whatever its size. */
  private def white(fill: String): Map[String, String] = Map(
    "x"      -> "-4",
    "y"      -> "-4",
    "width"  -> "100%",
    "height" -> "100%",
    "fill"   -> fill,
  )

  /** The elements of an image: its background, then its dark modules. */
  private def drawn(image: SvgElement): List[dom.Element] =
    val children = image.ref.childNodes.toList.map(_.asInstanceOf[dom.Element])
    assertEquals(
      children.map(_.nodeName),
      List("rect", "path"),
    )
    children

  private def attributes(element: dom.Element): Map[String, String] = element
    .asInstanceOf[FakeDom.Node]
    .attributes
    .toMap
