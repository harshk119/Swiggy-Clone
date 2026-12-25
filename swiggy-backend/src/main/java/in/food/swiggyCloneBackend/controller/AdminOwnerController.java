package in.food.swiggyCloneBackend.controller;

import in.food.swiggyCloneBackend.dto.AdminOwnerResponse;
import in.food.swiggyCloneBackend.dto.PageResponse;

import in.food.swiggyCloneBackend.enums.AccountStatus;
import in.food.swiggyCloneBackend.service.AdminOwnerService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/owners")
public class AdminOwnerController {

    private final AdminOwnerService ownerService;

    public AdminOwnerController(
            AdminOwnerService ownerService) {

        this.ownerService = ownerService;
    }

    // GET ALL OWNERS
    @GetMapping
    public PageResponse<AdminOwnerResponse> getOwners(

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            AccountStatus status,

            @RequestParam(required = false)
            Integer page,

            @RequestParam(required = false)
            Integer size) {

        return ownerService.getOwners(
                search,
                status,
                page,
                size
        );
    }

    // BLOCK OWNER
    @PatchMapping("/{id}/block")
    public AdminOwnerResponse blockOwner(
            @PathVariable("id") Long ownerId) {

        return ownerService.blockOwner(ownerId);
    }

    // UNBLOCK OWNER
    @PatchMapping("/{id}/unblock")
    public AdminOwnerResponse unblockOwner(
            @PathVariable("id") Long ownerId) {

        return ownerService.unblockOwner(ownerId);
    }
}