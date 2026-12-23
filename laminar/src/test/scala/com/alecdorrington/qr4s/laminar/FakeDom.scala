package com.alecdorrington.qr4s.laminar

import scala.scalajs.js

/**
  * A stand-in for the browser's document, as the tests run in Node, which has
  * none: only the few calls Laminar makes to build an element.
  */
object FakeDom:

  /** A node that remembers its attributes and children. */
  class Node(val nodeName: String) extends js.Object:

    val attributes: js.Dictionary[String] = js.Dictionary.empty

    val childNodes: js.Array[Node] = js.Array()

    def getAttribute(name: String): String | Null =
      attributes.getOrElse(name, null)

    def setAttribute(name: String, value: String): Unit =
      attributes(name) = value

    def removeAttribute(name: String): Unit = attributes -= name

    def appendChild(child: Node): Node =
      childNodes.push(child)
      child

  /** A document that makes nodes. */
  class Document extends js.Object:

    def createElement(name: String): Node = Node(name)

    def createElementNS(namespace: String, name: String): Node = Node(name)

  /** Makes a new, empty document the global one. */
  def install(): Document =
    val document = Document()
    js.Dynamic.global.globalThis.document = document
    document
