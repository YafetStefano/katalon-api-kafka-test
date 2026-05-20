import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.testobject.ResponseObject
import state.TestState

println("=== GET Post ===")

String objectId = TestState.createdObjectId

if (objectId == null || objectId.trim().isEmpty()) {
    println("ID kosong, pakai ID fallback buat demo.")
    objectId = "ff808181932c0f6501932c0f65010000"
}

println("Ambil data object ID: $objectId")

ResponseObject response = WS.sendRequest(findTestObject('GET_POST', [('objectId') : objectId]))

WS.verifyResponseStatusCode(response, 200)
WS.verifyElementPropertyValue(response, 'id', objectId)
WS.verifyElementPropertyValue(response, 'name', 'Katalon Test Device')
WS.verifyElementPropertyValue(response, 'data.year', 2026)
WS.verifyElementPropertyValue(response, 'data.price', 999.99)
WS.verifyElementPropertyValue(response, 'data.Hard disk size', '512 GB')

println("Data berhasil diambil dan valid.")
