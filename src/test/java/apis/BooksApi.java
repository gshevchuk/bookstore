package apis;

import io.restassured.response.Response;
import models.Book;
import utils.ApiClient;
import utils.Endpoints;

public class BooksApi extends ApiClient {
    private static final String BASE = Endpoints.booksBase();

    public Response list() { return get(BASE); }
    public Response getById(int id) { return get(BASE + "/" + id); }
    public Response create(Book book) { return post(BASE, book); }
    public Response update(int id, Book book) { return put(BASE + "/" + id, book); }
    public Response delete(int id) { return super.delete(BASE + "/" + id); }
}
