package in.food.swiggyCloneBackend.controller;

import in.food.swiggyCloneBackend.dto.PageResponse;
import in.food.swiggyCloneBackend.dto.PartnerCreateRequest;
import in.food.swiggyCloneBackend.dto.PartnerUpdateRequest;
import in.food.swiggyCloneBackend.dto.PartnerResponse;

import in.food.swiggyCloneBackend.enums.AccountStatus;
import in.food.swiggyCloneBackend.service.AdminPartnerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/partners")
public class AdminPartnerController {

    private final AdminPartnerService partnerService;

    public AdminPartnerController(
            AdminPartnerService partnerService) {

        this.partnerService = partnerService;
    }

    // GET ALL PARTNERS
    @GetMapping
    public PageResponse<PartnerResponse> getPartners(

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            AccountStatus status,

            @RequestParam(required = false)
            Integer page,

            @RequestParam(required = false)
            Integer size) {

        return partnerService.getPartners(
                search,
                status,
                page,
                size
        );
    }

    // CREATE PARTNER
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartnerResponse createPartner(
            @Valid @RequestBody PartnerCreateRequest request) {

        return partnerService.createPartner(request);
    }

    // UPDATE PARTNER
    @PutMapping("/{id}")
    public PartnerResponse updatePartner(
            @PathVariable("id") Long partnerId,
            @Valid @RequestBody PartnerUpdateRequest request) {

        return partnerService.updatePartner(
                partnerId, request
        );
    }

    // BLOCK PARTNER
    @PatchMapping("/{id}/block")
    public PartnerResponse blockPartner(
            @PathVariable("id") Long partnerId) {

        return partnerService.blockPartner(partnerId);
    }

    // UNBLOCK PARTNER
    @PatchMapping("/{id}/unblock")
    public PartnerResponse unblockPartner(
            @PathVariable("id") Long partnerId) {

        return partnerService.unblockPartner(partnerId);
    }
}