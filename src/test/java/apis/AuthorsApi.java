package apis;

import io.restassured.response.Response;
import models.Author;
import utils.ApiClient;
import utils.Endpoints;

public class AuthorsApi extends ApiClient {
    private static final String BASE = Endpoints.authorsBase();

    public Response list() { return get(BASE); }
    public Response getById(int id) { return get(BASE + "/" + id); }
    public Response create(Author author) { return post(BASE, author); }
    public Response update(int id, Author author) { return put(BASE + "/" + id, author); }
    public Response delete(int id) { return super.delete(BASE + "/" + id); }
}
