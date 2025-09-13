package tests;

import apis.BooksApi;
import io.restassured.http.ContentType;
import models.Book;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.*;

public class BooksApiTest {
    private BooksApi api;

    @BeforeClass
    public void setup() {
        api = new BooksApi();
    }

    @Test(description = "List all books returns 200 and non-empty array")
    public void listBooks() {
        var response = api.list();
        response.then().statusCode(200).contentType(ContentType.JSON);
        var items = response.jsonPath().getList("$", Book.class);
        assertThat(items).isNotNull();
        assertThat(items).isNotEmpty();
    }

    @Test(description = "Create a book with valid payload returns 200 and echoes fields")
    public void createBookHappyPath() {
        var newBook = Book.builder()
                .title("Test Title")
                .description("Test Description")
                .pageCount(123)
                .excerpt("Excerpt")
                .publishDate("2020-01-01T00:00:00Z")
                .build();
        var response = api.create(newBook);
        int status = response.statusCode();
        assertThat(status).isEqualTo(200);
        assertThat(response.jsonPath().getObject("$", Book.class)).usingRecursiveAssertion()
                .ignoringFields("id").isEqualTo(newBook);
    }

    @Test(description = "Get a book by ID returns 200 for existing")
    public void getBookById() {
        var response = api.getById(1);
        response.then().contentType(ContentType.JSON);
        int status = response.statusCode();
        assertThat(status).isEqualTo(200);
        assertThat(response.jsonPath().getObject("$", Book.class).getId()).isEqualTo(1);
    }

    @Test(description = "Update a book with valid payload")
    public void updateBookHappyPath() {
        var book = Book.builder()
                .id(10)
                .title("Updated Title")
                .description("Updated Desc")
                .pageCount(200)
                .excerpt("Ex")
                .publishDate("2021-01-01T00:00:00.000Z")
                .build();
        var res = api.update(10, book);
        int updateStatus = res.statusCode();
        assertThat(updateStatus).isIn(200);
        assertThat(res.jsonPath().getString("title")).isEqualTo("Updated Title");
    }

    @Test(description = "Delete existing or non-existing book")
    public void deleteBook() {
        var del = api.delete(1);
        assertThat(del.statusCode()).isEqualTo(200);
    }

    @Test(description = "Get a book by invalid ID returns 404")
    public void getBookByInvalidId() {
        api.getById(-999999).then().statusCode(404);
    }

    @Test(description = "Create a book missing required fields returns 400")
    public void createBookMissingFields() {
        var response = api.create(new Book());
        assertThat(response.statusCode()).isEqualTo(400);
    }

    @Test(description = "Update with missing fields returns 400")
    public void updateBookMissingFields() {
        Book book = new Book();
        var upResponse = api.update(1, book);
        assertThat(upResponse.statusCode()).isEqualTo(400);
    }

    @Test(description = "Update with invalid id returns 400")
    public void updateBookInvalidId() {
        var book = Book.builder()
                .id(-99999)
                .title("New Title")
                .description("Updated Desc")
                .pageCount(200)
                .excerpt("Ex")
                .publishDate("2021-01-01T00:00:00.000Z")
                .build();
        var upResponse = api.update(-99999, book);
        assertThat(upResponse.statusCode()).isEqualTo(400);
    }

    @Test(description = "Delete non-existing returns 404")
    public void deleteNonExisting() {
        var response = api.delete(-999999);
        assertThat(response.statusCode()).as("deleted book status code is not 404").isEqualTo(404);
    }
}
