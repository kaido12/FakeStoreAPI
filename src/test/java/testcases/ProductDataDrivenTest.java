package testcases;

import static io.restassured.RestAssured.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import pojo.Product;
import routes.Routes;

import static io.restassured.matcher.RestAssuredMatchers.*;

public class ProductDataDrivenTest extends BaseClass {
	
	int productId;

	@Test(dataProvider = "jsonDataProvider", dataProviderClass = utils.DataProviders.class)
	public void testAddNewProduct(Map<String,String> data) {
	
		String title = data.get("title");
		double price = Double.parseDouble(data.get("price"));
		String category = data.get("category");
		String description = data.get("description");
		String image = data.get("image");

		//String title, double price, String description, String image, String category
		Product newProduct = new Product(title, price, description, image, category);

		productId = given()
		    .contentType(ContentType.JSON)
		    .body(newProduct)
		.when()
		    .post(Routes.CREATE_PRODUCT)
		.then()
		    .log().body()
		    .statusCode(201)
		    .body("id", notNullValue())
		    .body("title", equalTo(newProduct.getTitle()))
		    .extract().jsonPath().getInt("id"); //Extracting Id from response body

		System.out.println("Created Id =====>  "+productId);
	
	}
	
	@Test
	public void testDeleteProduct() {		
		given()
			.pathParam("id", productId)
		.when()
			.delete(Routes.DELETE_PRODUCT)
		.then()
			.statusCode(200);
		System.out.println("Deleted Id =====>  "+productId);
	}
}
