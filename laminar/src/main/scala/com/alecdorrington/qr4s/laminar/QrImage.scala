package com.alecdorrington.qr4s.laminar

import com.alecdorrington.qr4s.QrCode
import com.raquo.laminar.api.L.*

/**
  * A [[QrCode]] as an inline SVG image for [[https://laminar.dev Laminar]],
  * quiet zone included, which a screen reader announces as an image by the
  * label it is given.
  *
  * The image has no size of its own: it scales to fit whatever box the page
  * gives it, through the class [[QrImage.className]]. Its dark modules take the
  * colour of the text around it unless given another, so `color` sets it, and
  * its light modules and quiet zone are white unless given another. Keep the
  * dark colour much darker than the light, as not every scanner reads an
  * inverted or low-contrast code.
  *
  * {{{
  * .qr4s-image {
  *   display: block;
  *   width: 12rem;
  *   color: #1C2333;
  * }
  * }}}
  *
  * No stylesheet is added to the page. The modules are drawn with crisp edges,
  * by the presentation attribute `shape-rendering`, which a stylesheet can
  * override.
  */
object QrImage:

  /** The class of every image, for a stylesheet to size and colour it by. */
  val className: String = "qr4s-image"

  /**
    * Draws a code.
    *
    * @param code
    *   The code to draw.
    *
    * @param label
    *   The accessible name of the image, such as `"QR code for example.com"`.
    *
    * @param dark
    *   The colour of the dark modules, in any SVG syntax.
    *
    * @param light
    *   The colour of the light modules and the quiet zone, which must be
    *   opaque.
    *
    * @return
    *   An `<svg>` element.
    */
  def apply
    (
      code: QrCode,
      label: String,
      dark: String = "currentColor",
      light: String = "#FFFFFF",
    )
    : SvgElement = svg.svg(
    cls                := className,
    role               := "img",
    aria.label         := label,
    svg.shapeRendering := "crispEdges",
    svg.viewBox        := code.viewBox,
    // The background fills the box, quiet zone included, whatever its size.
    svg.rect(
      svg.x      := s"-${ QrCode.quietZone }",
      svg.y      := s"-${ QrCode.quietZone }",
      svg.width  := "100%",
      svg.height := "100%",
      svg.fill   := light,
    ),
    svg.path(svg.d := code.svgPath, svg.fill := dark),
  )
