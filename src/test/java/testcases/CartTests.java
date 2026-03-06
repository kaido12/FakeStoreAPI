package testcases;

import routes.Routes;
import static io.restassured.RestAssured.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import payload.Payload;
import pojo.Cart;

public class CartTests extends BaseClass {

	@Test (enabled = true)
	public void getAllCarts() {
		given()
		.when()
			.get(Routes.GET_ALL_CARTS)
		.then()
			.statusCode(200)
			.body("size()", greaterThan(0));
	}
	

//	(2) Test to retrieve cart using id 
	@Test (enabled = true)
	public void testGetCartById() {

		int cartId = configReader.getIntProperty("cartId");
		given()
			.pathParam("id", cartId)
		.when()
			.get(Routes.GET_CART_BY_ID)
		.then()
			.statusCode(200)
			.body("id", equalTo(cartId))
			.log().body();
	}
	
	@Test (enabled = true)
	public void testGetCartsByDateRange() {
	    String startDate = configReader.getProperty("startdate");
	    String endDate = configReader.getProperty("enddate");

	    Response response = given()
	        .pathParam("startdate", startDate)
	        .pathParam("enddate", endDate)
	    .when()
	        .get(Routes.GET_CARTS_BY_DATE_RANGE)
	    .then()
	        .statusCode(200)
	        .body("size()", greaterThan(0)) // Validate that the response is not empty
	        .extract().response();

	    // Extract the list of cart dates
	    List<String> cartDates = response.jsonPath().getList("date");

	    // Validate cart dates
	     validateCartDatesWithinRange(cartDates, startDate, endDate);

	    assertThat(validateCartDatesWithinRange(cartDates, startDate, endDate), is(true));
	}
	
	@Test (enabled = true)
	public void testGetUserCart() {
	    int userId = configReader.getIntProperty("userId");

	    given()
	        .pathParam("userId", userId)
	    .when()
	        .get(Routes.GET_USER_CART)
	    .then()
	        .statusCode(200)
	        .body("userId", everyItem(equalTo(userId))); // Validate that the response contains the correct userId
	}
	
	@Test (enabled = true)
	public void testGetUserCartByDateRange() {
	    int userId = configReader.getIntProperty("userId");
	    String startDate = configReader.getProperty("startdate");
	    String endDate = configReader.getProperty("enddate");

	    Response response =  given()
	        .pathParam("userId", userId)
	        .pathParam("startdate", startDate)
	        .pathParam("enddate", endDate)
	    .when()
	        .get(Routes.GET_USER_CART_BY_DATE_RANGE)
	    .then()
	        .statusCode(200)
	        .body("userId", everyItem(equalTo(userId))) // Validate that the response contains the correct userId
	        .extract().response();
	    
	 // Extract the list of cart dates
	    List<String> cartDates = response.jsonPath().getList("date");

	    // Validate cart dates
	     validateCartDatesWithinRange(cartDates, startDate, endDate);

	    assertThat(validateCartDatesWithinRange(cartDates, startDate, endDate), is(true));
	}
	

	@Test (enabled = true)
	public void testGetCartsWithLimit() {
	    int limit = configReader.getIntProperty("limit");
	    given()
	        .pathParam("limit", limit)
	    .when()
	        .get(Routes.GET_CARTS_WITH_LIMIT)
	    .then()
	        .statusCode(200)
	        .body("size()", lessThanOrEqualTo(limit)); // Validate that the response size is within the limit
	}
	

	@Test (enabled = true)
	public void testGetCartsSortedDesc() {
	    Response response = given()
	        .pathParam("order", "desc")
	        .when()
	        	.get(Routes.GET_CARTS_SORTED)
	        .then()
	        	.statusCode(200)
	        	.body("size()", greaterThan(0)) // Validate that the response is not empty
	        	.extract().response();

	    // Parse response to get product IDs
	    List<Integer> cartIds = response.jsonPath().getList("id", Integer.class);

	    // Validate IDs are sorted in descending order (calling helper method)
	    assertThat(isSortedDescending(cartIds), is(true));
	}

	@Test (enabled = true)
	public void testGetCartsSortedAsc() {
	    Response response = given()
	        .pathParam("order", "asc")
	        .when()
	        	.get(Routes.GET_CARTS_SORTED)
	        .then()
	        	.statusCode(200)
	        	.body("size()", greaterThan(0)) // Validate that the response is not empty
	        	.extract().response();

	    // Parse response to get product IDs
	    List<Integer> cartIds = response.jsonPath().getList("id", Integer.class);

	    // Validate IDs are sorted in ascending order (calling helper method)
	    assertThat(isSortedAscending(cartIds), is(true));
	}


	@Test (enabled = true)
	public void testCreateCart() {
		int userId = configReader.getIntProperty("userId");
	    Cart newCart=Payload.cartPayload(userId); //Passing userId is 1

	    given()
	        .contentType(ContentType.JSON)
	        .body(newCart)
	    .when()
	        .post(Routes.CREATE_CART)
	    .then()
	        .statusCode(201)
	        .body("id", notNullValue()) // Validate that the cart ID in response is not null
	        .body("userId", notNullValue()) // Validate that the user ID in response is not null
	        .body("products.size()", greaterThan(0));
	}
	

	@Test (enabled = true)
	public void testUpdateCart() {
	    int userId = configReader.getIntProperty("userId");
	    int cartId = configReader.getIntProperty("cartId");

	    Cart updateCart = Payload.cartPayload(userId); //userId passing
	    given()
	        .pathParam("id", cartId)
	        .contentType(ContentType.JSON)
	        .body(updateCart)
	    .when()
	        .put(Routes.UPDATE_CART)
	    .then()
	        .statusCode(200)
	        .body("id", equalTo(cartId)) // Validate that the response contains the correct cart ID
	        .body("userId", notNullValue())
	        .body("products.size()", equalTo(1));
	}
	
	@Test
	public void testDeleteCart() {
	    int cartId = configReader.getIntProperty("cartId");

	    given()
	        .pathParam("id", cartId)
	    .when()
	        .delete(Routes.DELETE_CART)
	    .then()
	        .statusCode(200);
	        
	}
	


}
