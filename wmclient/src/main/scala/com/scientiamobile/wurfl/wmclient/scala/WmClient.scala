/*
Copyright 2020 ScientiaMobile Inc. http://www.scientiamobile.com
Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at
http://www.apache.org/licenses/LICENSE-2.0
Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
*/
package com.scientiamobile.wurfl.wmclient.scala

import java.util

import com.scientiamobile.wurfl.wmclient.{Model, WmException}
import javax.servlet.http.HttpServletRequest

/**
 * Class for Scala WM client. It is a wrapper for WURFL Microservice Java client to give Scala developers a more friendly
 * access to WURFL Microservice API.<br>
 *   WURFL Microservice Java client is mandatory to run the Scala one.
 * Author(s):  Andrea Castello
 * Date: 17/09/2020.
 */
class WmClient(private var wmjclient: com.scientiamobile.wurfl.wmclient.WmClient) {

  def lookupUseragent(userAgent: String): Model#JSONDeviceData = wmjclient.lookupUseragent(userAgent)

  /**
   * Performs a device detection using an HTTP request object, as passed from Java Web applications.
   * Throws WmException in case a connection error occurs or malformed data are received from the server.
   *
   * This method depends on the `javax.servlet` API, which is `provided`-scoped and not supplied
   * transitively; callers must have a servlet API on their own classpath. It also uses the legacy
   * `javax.servlet` namespace, so a `jakarta.servlet` request (Tomcat 10+, Spring 6 / Spring Boot 3)
   * cannot be passed to it. Where you only have the headers, or you are on a Jakarta stack, prefer
   * [[lookupHeaders]], which needs no servlet API.
   *
   * @param request an instance of HTTPServletRequest
   * @return An object containing the device capabilities
   * @see [[lookupHeaders]]
   */
  def lookupRequest(request: HttpServletRequest): Model#JSONDeviceData = wmjclient.lookupRequest(request)

  /**
   * @return A JSONInfoData instance holding the capabilities exposed from WM server, the headers used for device detection, WURFL file and API version.
   *         Throws WmException in case a connection error occurs or malformed data are received from the server.
   */
  def getInfo(): Model#JSONInfoData = wmjclient.getInfo

  /**
   * Returns the device matching the given WURFL ID.
   * Throws WmException in case the WURFL ID is null, empty or unknown, a connection error occurs, or malformed data are received from the server.
   *
   * @param deviceId a WURFL device identifier
   * @return An object containing the device capabilities
   */
  def lookupDeviceId(deviceId:String): Model#JSONDeviceData = wmjclient.lookupDeviceId(deviceId)

  /**
   * Performs a device detection using a map containing the http request headers.
   * Headers are handled as case insensitive (ie: header name "User-Agent" is equal to "UsEr-aGent")
   * Throws WmException in case a connection error occurs or malformed data are received from the server.
   *
   * @param headers a map of HTTP header names to values
   * @return An object containing the device capabilities
   */
  def lookupHeaders (headers: util.Map[String, String]): Model#JSONDeviceData = wmjclient.lookupHeaders(headers)

  /**
   * @return a string array of all device brand_name values known to the WM server. Throws WmException in case a connection error occurs
   *         or malformed data are received from the server.
   */
  def getAllDeviceMakes(): Array[String] = wmjclient.getAllDeviceMakes

  /**
   * @param make a brand name
   * @return An array of com.scientiamobile.wurfl.wmclient.Model#JSONModelMktName (exposed by Java client API) that contain values for model_name
   *         and marketing_name (the latter, if available). Throws WmException In case a connection error occurs, malformed data are sent, or the given brand name parameter does not exist in WM server.
   */
  def getAllDevicesForMake(make: String): Array[com.scientiamobile.wurfl.wmclient.Model.JSONModelMktName] = wmjclient.getAllDevicesForMake(make)

  /**
   * @return an array of all device_os values known to the WM server. Throws WmException in case a connection error occurs
   *         or malformed data are received from the server.
   */
  def getAllOSes(): Array[String] = wmjclient.getAllOSes

  /**
   * Returns the known versions of the given device OS.
   *
   * @param osName a device OS name
   * @return an array containing the device_os_version values for the given os_name. Throws WmException in case a connection error occurs,
   *         or malformed data are received from the server.
   */
  def getAllVersionsForOS(osName: String): Array[String] = wmjclient.getAllVersionsForOS(osName)

  /**
   * Sets WURFL Microservice cache client size
   * @param size the desired cache size
   */
  def setCacheSize(size: Int) = wmjclient.setCacheSize(size)

  /**
   * Sets the connection and transfer timeouts, in seconds, used on every request.
   * A value &lt;= 0 selects the default (10s connection, 60s transfer). Forwards to the Java client.
   * @param connection connection timeout in seconds
   * @param transfer transfer timeout in seconds
   */
  def setHTTPTimeout(connection: Int, transfer: Int): Unit = wmjclient.setHTTPTimeout(connection, transfer)

  /**
   * Sets the list of static capabilities that WURFL microservice client will return with each device detection request
   * @param staticCaps list of desired static capabilities
   */
  def setRequestedStaticCapabilities(staticCaps: Array[String]) = wmjclient.setRequestedStaticCapabilities(staticCaps)

  /**
   * Sets the list of virtual capabilities that WURFL microservice client will return with each device detection request
   * @param vCaps list of desired virtual capabilities
   */
  def setRequestedVirtualCapabilities(vCaps: Array[String]) = wmjclient.setRequestedVirtualCapabilities(vCaps)

  /**
   * @param capName capability name
   * @return true if the given static capability is handled by this client, false otherwise
   */
  def hasStaticCapability(capName: String): Boolean = wmjclient.hasStaticCapability(capName)

  /**
   * @param vcapName capability name
   * @return true if the given virtual capability is handled by this client, false otherwise
   */
  def hasVirtualCapability(vcapName: String): Boolean = wmjclient.hasVirtualCapability(vcapName)

  /**
   * Sets the capabilities (static and virtual together) that the client will request on every device
   * detection, replacing any previously set selection. Passing null clears the selection, so the server
   * returns all available capabilities. Changing the selection clears the client caches.
   * @param capsList the capabilities to request, or null to request them all
   */
  def setRequestedCapabilities(capsList: Array[String]) = wmjclient.setRequestedCapabilities(capsList)

  /**
   * Deallocates all resources used by client. All subsequent usage of client will result in a WmException (you need to create the client again
   * with a call to WmClient.apply). Throws WmException in case the client resources cannot be released.
   *
   */
  def destroyConnection() = wmjclient.destroyConnection

  /**
   * @return All static capabilities handled by this client
   */
  def getStaticCaps(): Array[String] = wmjclient.getStaticCaps

  /**
   * @return All the virtual capabilities handled by this client
   */
  def getVirtualCaps(): Array[String] = wmjclient.getVirtualCaps

  /**
   * @return list all HTTP headers used for device detection by this client
   */
  def getImportantHeaders(): Array[String] = wmjclient.getImportantHeaders

  /**
   * @return this WURFL Microservice Scala client version (owned by the Scala client, not forwarded from the Java client)
   */
  def getApiVersion(): String = WmClient.API_VERSION

  /**
   * @return the sizes of the WURFL Microservice client cache. The returned array has two elements:
   *         the first one is the one used with deviceID lookups,
   *         the second one is the one used with headers/request/user-agent lookups.
   */
  def getActualCacheSizes(): Array[Int] = wmjclient.getActualCacheSizes

  /**
   * @return a snapshot of the cache hit/miss statistics for the user-agent and device-id caches.
   *         Hits and misses are counted only while caching is enabled; the counters are reset by
   *         resetCacheStats() and whenever the caches are cleared (requested capabilities change or
   *         server data reload). The underlying Java client counters are thread-safe.
   */
  def getCacheStats(): com.scientiamobile.wurfl.wmclient.Model.JSONStatsData = wmjclient.getCacheStats

  /**
   * Resets the cache hit/miss counters to zero and stamps the last reset time with the current time.
   * It only resets the statistics; it does not clear the cached data.
   */
  def resetCacheStats(): Unit = wmjclient.resetCacheStats()

}

object WmClient {

  // Scala client's own API version. Keep in step with the version in pom.xml / build.sbt.
  val API_VERSION: String = "3.0.0"

  def apply(scheme: String, host: String, port: String, baseUri: String): WmClient =
  // Prepend the Scala token so the WM server can tell Scala traffic apart from the wrapped Java client.
    new WmClient(com.scientiamobile.wurfl.wmclient.WmClient.create(
      scheme, host, port, baseUri, s"scala-wmclient-api-$API_VERSION "))
}