package com.example.phoneowner;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

@Path("/phone-owner")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Phone Owner API", description = "Operations to retrieve phone line owner data")
// @Authenticated
public class PhoneOwnerResource {

    private static final Logger LOG = Logger.getLogger(PhoneOwnerResource.class);

    @Inject
    PhoneOwnerRepository repository;

    @GET
    @Operation(summary = "List all phone owners", description = "Retrieves all phone line owners")
    @APIResponse(responseCode = "200", description = "List of phone owners", content = @Content(schema = @Schema(implementation = PhoneOwner.class)))
    public Response listAll() {
        return Response.ok(repository.listAll()).build();
    }

    @GET
    @Path("/{phoneNumber}")
    @Operation(summary = "Get phone owner by phone number", description = "Retrieves phone line owner data using the phone number as key")
    @APIResponse(responseCode = "200", description = "Phone owner found", content = @Content(schema = @Schema(implementation = PhoneOwner.class)))
    @APIResponse(responseCode = "404", description = "Phone owner not found")
    public Response getByPhoneNumber(
            @Parameter(description = "Phone number used as lookup key", required = true, example = "5511998760001")
            @PathParam("phoneNumber") String phoneNumber) {
        LOG.infof("phone-owner-provider received request for phoneNumber: %s", phoneNumber);
        PhoneOwner owner = repository.findByPhoneNumber(phoneNumber);
        if (owner == null) {
            throw new NotFoundException();
        }
        return Response.ok(owner).build();
    }
}
