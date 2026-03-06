package testcases;

import io.restassured.http.ContentType;
import payload.Payload;
import pojo.Login;
import routes.Routes;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import org.testng.annotations.Test;

public class LoginTests extends BaseClass {

	@Test (enabled = true)
	public void testInvalidUserLogin() {
	    Login newLogin=Payload.loginPayload();
	    
	    given()
	        .contentType(ContentType.JSON)
	        .body(newLogin)
	    .when()
	        .post(Routes.AUTH_LOGIN)
	    .then()
	        .log().body()
	        .statusCode(401) // Expecting 401 for unauthorized access
	        .body(equalTo("username or password is incorrect")); //validate the message in the response body
	}
	
	@Test (enabled = false)
	public void testValidUserLogin() {
	//Getting valid credentials from config.properties file
		String username = configReader.getProperty("username");
		String password = configReader.getProperty("password");
		
		Login correctLogin=new Login(username,password);

		given()
			.contentType(ContentType.JSON)
			.body(correctLogin)
		.when()
			.post(Routes.AUTH_LOGIN)
		.then()
			.log().body()
			.statusCode(200) // Expecting 200 for authorized access
			.body("token", notNullValue()); // Validate the response token should be null
	}
	

}
