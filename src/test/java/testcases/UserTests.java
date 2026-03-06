package testcases;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import payload.Payload;
import pojo.User;

import static io.restassured.RestAssured.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

import routes.Routes;

public class UserTests extends BaseClass {


	//1) Fetch all the users
	@Test(enabled = true)
	public void testGetAllUsers() {
	    given()
	    .when()
	        .get(Routes.GET_ALL_USERS)
	    .then()
	        .statusCode(200)
	        .log().body()
	        .contentType(ContentType.JSON)
	        .body("size()", greaterThan(0));
	}
//	(2) Fetch user by Id
	@Test (enabled = true)
	public void testGetSingleUserById() {

		int userId = configReader.getIntProperty("userId");
		given()
			.pathParam("id", userId)
		.when()
			.get(Routes.GET_USER_BY_ID)
		.then()
			.statusCode(200)
			.log().body();
	}
	
//	(3) Fetch limited number of Users
	@Test(enabled = true)
	public void testGetLimitedUsers() {
		
	    given()
	        .pathParam("limit", 3) //if url has queryparam key attached then use pathparam to give value to queryparam
	    .when()
	        .get(Routes.GET_USERS_WITH_LIMIT)
	    .then()
	        .statusCode(200)
	        .log().body()
	        .body("size()", equalTo(3));
	}
	
	//(4) Test to retrieve users sorted in descending order
		@Test (enabled = true)
		public void testGetSortedUsersDesc() {
		    Response response=given()
		    	.pathParam("order", "desc") //if url has queryparam key attached then use pathparam to give value to queryparam
		    .when()
		        .get(Routes.GET_USERS_SORTED)
		    .then()
		        .statusCode(200)
		        .extract().response();

		    List<Integer> userIds=response.jsonPath().getList("id", Integer.class);
		    assertThat(isSortedDescending(userIds),is(true));
		}
		
		//(5) Test to retrieve users sorted in ascending order
			@Test (enabled = true)
		public void testGetSortedUsersAsc() {
		    Response response=given()
		    	.pathParam("order", "asc") //if url has queryparam key attached then use pathparam to give value to queryparam
		    .when()
		        .get(Routes.GET_USERS_SORTED)
		    .then()
		        .statusCode(200)
		        .extract().response();

		    List<Integer> userIds=response.jsonPath().getList("id", Integer.class);
		    assertThat(isSortedAscending(userIds),is(true));
		}
		
//		(6) Create new user
		@Test (enabled = true)
		public void testAddNewUser() {
			
		    User newUser = Payload.userPayload();
		    
		    given()
		        .contentType(ContentType.JSON)
		        .body(newUser)
		    .when()
		        .post(Routes.CREATE_USER)
		    .then()
		        .statusCode(201)
		        .body("id", notNullValue())
		        .log().all();
		}
		
//		(7) Update user
		@Test
		public void testUpdateUser() {
		    int userId=configReader.getIntProperty("userId");
		    
		    User updateUser=Payload.userPayload();

		    given()
		        .contentType(ContentType.JSON)
		        .pathParam("id", userId)
		        .body(updateUser)
		    .when()
		        .put(Routes.UPDATE_USER)
		    .then()
		        .log().body()
		        .statusCode(200)
		        .body("username",equalTo(updateUser.getUsername()));
		}

//		(8) delete user
		@Test
		public void testDeleteUser() {
		    int userId=configReader.getIntProperty("userId");

		    given()
		        .pathParam("id", userId)
		    .when()
		        .delete(Routes.DELETE_USER);
		}
	
			
	
}
