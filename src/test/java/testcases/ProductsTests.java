package testcases;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import payload.Payload;
import pojo.Product;

import static io.restassured.RestAssured.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

import static io.restassured.matcher.RestAssuredMatchers.*;
import routes.Routes;

public class ProductsTests extends BaseClass {

//	(1) Test to retrieve all products
	@Test(enabled = true)
	public void testGetAllProducts() {
		given()
		.when()
			.get(Routes.GET_ALL_PRODUCTS)

		.then()
			.statusCode(200)
			.body("size()", greaterThan(0))
			.extract().response().body();
//			.log().all();
	}

//	(2) Test to retrieve a single product
	@Test (enabled = true)
	public void testGetSingleProductById() {

		int productId = configReader.getIntProperty("productId");
		given()
			.pathParam("id", productId)
		.when()
			.get(Routes.GET_PRODUCT_BY_ID)
		.then()
			.statusCode(200)
			.log().body();

	}
	

	//(3) Test to retrieve a limited number of products
	@Test (enabled = true)
	public void testGetLimitedProducts() {
		
	    given()
	        .pathParam("limit", 3) //if url has queryparam key attached then use pathparam to give value to queryparam
	    .when()
	        .get(Routes.GET_PRODUCTS_WITH_LIMIT)
	    .then()
	        .statusCode(200)
	        .log().body()
	        .body("size()", equalTo(3));
	}
	

	//(4) Test to retrieve products sorted in descending order
	@Test (enabled = true)
	public void testGetSortedProductsDesc()
	{
	    Response response=given()
	    	.pathParam("order", "desc") //if url has queryparam key attached then use pathparam to give value to queryparam
	    .when()
	        .get(Routes.GET_PRODUCTS_SORTED)
	    .then()
	        .statusCode(200)
	        .extract().response();

	    List<Integer> productIds=response.jsonPath().getList("id", Integer.class);
	    assertThat(isSortedDescending(productIds),is(true));
	}
	
	//(5) Test to retrieve products sorted in ascending order
		@Test (enabled = true)
		public void testGetSortedProductsAsc()
		{
		    Response response=given()
		    	.pathParam("order", "asc") //if url has queryparam key attached then use pathparam to give value to queryparam
		    .when()
		        .get(Routes.GET_PRODUCTS_SORTED)
		    .then()
		        .statusCode(200)
		        .extract().response();

		    List<Integer> productIds=response.jsonPath().getList("id", Integer.class);
		    assertThat(isSortedAscending(productIds),is(true));
		}
		
		
		//(6) Test to get all product categories
		@Test (enabled = true)
		public void testGetAllCategories() {
		    given()
		    .when()
		        .get(Routes.GET_ALL_CATEGORIES)
		    .then()
		        .statusCode(200)
		        .log().body();
//		        .body("size()", greaterThan(0));
		}
		
//		(7) Test to get product by a category
		@Test (enabled = true)
		public void testGetProductByCategory() {

			given()
				.pathParam("category", "electronics")
			.when()
				.get(Routes.GET_PRODUCTS_BY_CATEGORY)
			.then()
				.statusCode(200)
				.log().body()
				.body("category", everyItem(notNullValue()))
				.body("category", everyItem(equalTo("electronics")));
		}
		
	
		//(8) Test to add a new product
		@Test (enabled = true)
		public void testAddNewProduct() {
			
		    Product newProduct = Payload.productPayload();
		    
		    int productId = given()
		        .contentType(ContentType.JSON)
		        .body(newProduct)
		    .when()
		        .post(Routes.CREATE_PRODUCT)
		    .then()
		        .log().body()
		        .statusCode(201)
		        .body("id", notNullValue())
		        .body("title", equalTo(newProduct.getTitle()))
		    	.extract().jsonPath().getInt("id"); // Extracting id from response body
		}
		
		
		//9) Test to update an existing product
		@Test (enabled = true)
		public void testUpdateProduct() {
		    int productId=configReader.getIntProperty("productId");
		    Product updatedPayload=Payload.productPayload();

		    given()
		        .contentType(ContentType.JSON)
		        .body(updatedPayload)
		        .pathParam("id", productId)
		    .when()
		        .put(Routes.UPDATE_PRODUCT)
		    .then()
		        .log().body()
		        .statusCode(200)
		        .body("title", equalTo(updatedPayload.getTitle()));
		}
		
	
		//(10) test to delete a product
		@Test
		public void testDeleteProduct() {
		    int productId=configReader.getIntProperty("productId");

		    given()
		        .pathParam("id",productId)
		    .when()
		        .delete(Routes.DELETE_PRODUCT)
		    .then()
		        .statusCode(200);
		}
	
	
	
	
}
