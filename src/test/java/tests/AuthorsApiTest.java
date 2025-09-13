package tests;

import apis.AuthorsApi;
import io.restassured.http.ContentType;
import models.Author;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthorsApiTest {
    private AuthorsApi api;

    @BeforeClass
    public void setup() { api = new AuthorsApi(); }

    @Test(description = "List all authors")
    public void listAuthors() {
        var response = api.list();
        response.then().statusCode(200).contentType(ContentType.JSON);
        var items = response.jsonPath().getList("$", Author.class);
        assertThat(items).isNotNull();
        assertThat(items).isNotEmpty();
    }

    @Test(description = "Create an author with valid payload returns 200 and echoes fields")
    public void createAuthor() {
        var newAuthor = Author.builder()
                .idBook(1)
                .id(1)
                .lastName("Last Name")
                .firstName("First Name")
                .build();
        var response = api.create(newAuthor);
        int status = response.statusCode();
        assertThat(status).isEqualTo(200);
        assertThat(response.jsonPath().getObject("$", Author.class)).isEqualTo(newAuthor);
    }


    @Test(description = "Get a author by ID returns 200 for existing")
    public void getAuthorById() {
        var response = api.getById(1);
        response.then().contentType(ContentType.JSON);
        int status = response.statusCode();
        assertThat(status).isEqualTo(200);
        assertThat(response.jsonPath().getObject("$", Author.class).getId()).isEqualTo(1);
    }

    @Test(description = "Update a author with valid payload")
    public void updateAuthorHappyPath() {
        var author = Author.builder()
                .idBook(1)
                .id(1)
                .lastName("Updated last Name")
                .firstName("Updated first Name")
                .build();
        var res = api.update(10, author);
        int updateStatus = res.statusCode();
        assertThat(updateStatus).isIn(200);
        var authorResponse = res.jsonPath().getObject("$", Author.class);
        assertThat(authorResponse.getLastName()).isEqualTo("Updated last Name");
        assertThat(authorResponse.getFirstName()).isEqualTo("Updated first Name");
    }

    @Test(description = "Delete existing or non-existing author")
    public void deleteAuthor() {
        var response = api.delete(1);
        assertThat(response.statusCode()).isEqualTo(200);
    }

    @Test(description = "Get a author by invalid ID returns 404")
    public void getAuthorByInvalidId() {
        api.getById(-999999).then().statusCode(404);
    }

    @Test(description = "Create a author missing required fields returns 400")
    public void createAuthorMissingFields() {
        var response = api.create(new Author());
        assertThat(response.statusCode()).isEqualTo(400);
    }

    @Test(description = "Update with missing fields returns 400")
    public void updateAuthorMissingFields() {
        var author = new Author();
        var upResponse = api.update(1, author);
        assertThat(upResponse.statusCode()).isEqualTo(400);
    }

    @Test(description = "Update with invalid id returns 400")
    public void updateAuthorInvalidId() {
        var author = Author.builder()
                .idBook(1)
                .id(-99999)
                .lastName("Updated last Name")
                .firstName("Updated first Name")
                .build();
        var upResponse = api.update(-99999, author);
        assertThat(upResponse.statusCode()).isEqualTo(400);
    }

    @Test(description = "Delete non-existing returns 404")
    public void deleteNonExisting() {
        var response = api.delete(-999999);
        assertThat(response.statusCode()).as("deleted author status code is not 404").isEqualTo(404);
    }
}
