import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.util.KeywordUtil
import state.TestState

// Tujuan: Katalon sebagai producer (POST) dan consumer (GET) di REST API

println("=== REST API Integration Test ===")

// 1. POST — buat data baru
println("\n[1] POST — buat object baru...")
WebUI.callTestCase(findTestCase('API/POST_CreatePost'), [:], FailureHandling.STOP_ON_FAILURE)
println("Object dibuat, ID: ${TestState.createdObjectId}")

// 2. GET — ambil dan validasi data
println("\n[2] GET — ambil dan cek datanya...")
WebUI.callTestCase(findTestCase('API/GET_Post'), [:], FailureHandling.STOP_ON_FAILURE)
println("Data valid.")

// 3. DELETE — bersihin data
println("\n[3] DELETE — hapus object...")
ResponseObject deleteResponse = WS.sendRequest(findTestObject('DELETE_Object', [('objectId'): TestState.createdObjectId]))
WS.verifyResponseStatusCode(deleteResponse, 200)
println("Object berhasil dihapus.")

println("\n=== Selesai ===")
KeywordUtil.markPassed("✓ REST API test passed — POST, GET, DELETE semua oke.")
