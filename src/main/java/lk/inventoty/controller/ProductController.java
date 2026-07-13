package lk.inventoty.controller;

import lk.inventoty.Dto.ProductDTO;
import lk.inventoty.dao.ProductDAO;
import lk.inventoty.entity.Product;
import lk.inventoty.entity.Supplier;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Path("/product")
public class ProductController {

    private final ProductDAO productDAO = new ProductDAO();


    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllProducts() {
        try {
            List<Product> products=productDAO.getAllProducts();
            List<ProductDTO> dtoList=new ArrayList<>();
            for (Product p:products) {
                Integer supplierId = (p.getSupplier() != null) ? p.getSupplier().getId() : null;
                String supplierName=(p.getSupplier() != null) ? p.getSupplier().getName() : null;

                ProductDTO dto=new ProductDTO(
                        p.getId(),
                        p.getName(),
                        p.getQuantity(),
                        p.getPrice(),
                        p.getMinStockLevel(),
                        supplierId,
                        supplierName

                );
                dtoList.add(dto);
            }
        return Response.ok().entity(dtoList).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Database error!\"}")
                    .build();
        }
    }


    @OPTIONS
    public Response preflight() {
        return Response.ok().build();
    }

    @OPTIONS
    @Path("/update-stock")
    public Response preflightUpdateStock() {
        return Response.ok().build();
    }

    @POST
    @Path("/update-stock")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateStock(List<ProductDTO>  productDTOs) {
        try {
            if (productDTOs == null || productDTOs.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"status\":\"Failed\", \"message\":\"No product data received!\"}")
                        .build();
            }

          List<Product> productsave=new ArrayList<>();
            for(ProductDTO dto:productDTOs){
                Product p=new Product();
                     p.setId(dto.getId());
                     p.setName(dto.getName());
                     p.setQuantity(dto.getQuantity());
                     p.setPrice(dto.getPrice());
                     p.setMinStockLevel(dto.getMinStockLevel());

                     if(dto.getSupplierId()!=null){
                         Supplier supplier=new Supplier();
                         supplier.setId(dto.getSupplierId());
                         p.setSupplier(supplier);
                     }

                     productsave.add(p);

            }
            boolean success = productDAO.saveOrUpdateProducts(productsave);
            if (success) {
                return Response.ok("{\"status\":\"Success\", \"message\":\"Stock database save success!\"}").build();
            } else {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"status\":\"Failed\", \"message\":\"Database update failed\"}")
                        .build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"status\":\"Error\", \"message\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }
}