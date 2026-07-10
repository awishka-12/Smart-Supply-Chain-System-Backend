package lk.inventoty.controller;

import lk.inventoty.dao.ProductDAO;
import lk.inventoty.entity.Product;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/product")
public class ProductController {

    private final ProductDAO productDAO = new ProductDAO();

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllProducts() {
        try {
            List<Product> products = productDAO.getAllProducts();


            return Response.ok(products).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Database error!\"}")
                    .build();
        }
    }


    @POST
            @Path("/update-stock")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateStock(List<Product> products) {
       try {
           if(products == null||products.isEmpty()) {
               return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"status\":\"Failed\", \"message\":\"No product data received!\"}")
                       .build();
           }

      boolean success=productDAO.saveOrUpdateProducts(products);

           if(success) {
               return Response.ok
                       ("{\"status\":\"Success\", \"message\":\"Stock database save success!\"}")
                       .build();
           }else {
               return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"status\":\"Failed\", \"message\":\"Database update failed\"}")
                       .build();
           }

       }catch (Exception e) {
           e.printStackTrace();
           return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                   .entity("{\"status\":\"Error\", \"message\":\"" + e.getMessage() + "\"}")
                   .build();
       }
    }
}
