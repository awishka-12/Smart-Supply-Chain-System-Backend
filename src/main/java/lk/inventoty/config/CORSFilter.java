package lk.inventoty.config;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;

@Provider
public class CORSFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        // 🌍 ඕනෑම Origin එකකට (Live Server, Python Server වගේ) Access දීමට
        responseContext.getHeaders().add("Access-Control-Allow-Origin", "*");

        // 🔑 පාවිච්චි කරන්න ඉඩ දෙන HTTP Methods
        responseContext.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");

        // 📑允许 (Allow) කරන Headers වර්ග
        responseContext.getHeaders().add("Access-Control-Allow-Headers", "Origin, X-Requested-With, Content-Type, Accept, Authorization");

        // Browser එකෙන් මුලින්ම එවන OPTIONS (Preflight) request එකකට කෙලින්ම OK දීමට
        if (requestContext.getMethod().equalsIgnoreCase("OPTIONS")) {
            responseContext.setStatus(200);
        }
    }
}
