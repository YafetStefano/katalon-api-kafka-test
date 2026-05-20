import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.testobject.ResponseObject
import groovy.json.JsonSlurper
import state.TestState

println("=== POST CreatePost ===")

ResponseObject response = WS.sendRequest(findTestObject('POST_CreatePost'))

WS.verifyResponseStatusCode(response, 200)

JsonSlurper slurper = new JsonSlurper()
Map parsedResponse = slurper.parseText(response.getResponseBodyContent())

String objectId = parsedResponse.id
println("Object dibuat, ID: $objectId")

WS.verifyElementPropertyValue(response, 'name', 'Katalon Test Device')
WS.verifyElementPropertyValue(response, 'data.year', 2026)

TestState.createdObjectId = objectId
println("ID disimpan ke TestState: $objectId")
