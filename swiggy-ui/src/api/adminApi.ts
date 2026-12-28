import { request } from "./client";

import type {
    LoginResponse,
    PageResponse,
    AdminRestaurant,
    Partner,
    AdminUser,
    AdminOwner,
    ApprovalStatus,
    AccountStatus,
    PartnerCreateRequest,
    PartnerUpdateRequest
} from "../types/admin";

// Shared query parameters

interface ListParams<S> {
    search?: string;
    status?: S;
    page?: number;
    size?: number;
}

function buildQuery(
    params: ListParams<string>
): string {

    const query = new URLSearchParams();

    if (params.search?.trim()) {
        query.set("search", params.search.trim());
    }

    if (params.status) {
        query.set("status", params.status);
    }

    query.set("page", String(params.page ?? 0));
    query.set("size", String(params.size ?? 10));

    return query.toString();
}


// AUTHENTICATION

export function adminLogin(
    email: string,
    password: string
) {
    return request<LoginResponse>(
        "/api/auth/staff/login",
        {
            method: "POST",
            body: JSON.stringify({
                email,
                password,
                role: "ADMIN"
            })
        }
    );
}


// RESTAURANT APIs

export function getRestaurants(
    params: ListParams<ApprovalStatus> = {}
) {
    return request<PageResponse<AdminRestaurant>>(
        `/api/admin/restaurants?${buildQuery(params)}`
    );
}

export function approveRestaurant(id: number) {

    return request<AdminRestaurant>(
        `/api/admin/restaurants/${id}/approve`,
        {
            method: "PATCH"
        }
    );
}

export function rejectRestaurant(
    id: number,
    reason: string
) {
    return request<AdminRestaurant>(
        `/api/admin/restaurants/${id}/reject`,
        {
            method: "PATCH",
            body: JSON.stringify({ reason })
        }
    );
}

export function blockRestaurant(id: number) {

    return request<AdminRestaurant>(
        `/api/admin/restaurants/${id}/block`,
        {
            method: "PATCH"
        }
    );
}

export function unblockRestaurant(id: number) {

    return request<AdminRestaurant>(
        `/api/admin/restaurants/${id}/unblock`,
        {
            method: "PATCH"
        }
    );
}


// DELIVERY PARTNER APIs

export function getPartners(
    params: ListParams<AccountStatus> = {}
) {
    return request<PageResponse<Partner>>(
        `/api/admin/partners?${buildQuery(params)}`
    );
}

export function createPartner(
    data: PartnerCreateRequest
) {
    return request<Partner>(
        "/api/admin/partners",
        {
            method: "POST",
            body: JSON.stringify(data)
        }
    );
}

export function updatePartner(
    id: number,
    data: PartnerUpdateRequest
) {
    return request<Partner>(
        `/api/admin/partners/${id}`,
        {
            method: "PUT",
            body: JSON.stringify(data)
        }
    );
}

export function blockPartner(id: number) {

    return request<Partner>(
        `/api/admin/partners/${id}/block`,
        {
            method: "PATCH"
        }
    );
}

export function unblockPartner(id: number) {

    return request<Partner>(
        `/api/admin/partners/${id}/unblock`,
        {
            method: "PATCH"
        }
    );
}


// CUSTOMER APIs

export function getUsers(
    params: ListParams<AccountStatus> = {}
) {
    return request<PageResponse<AdminUser>>(
        `/api/admin/users?${buildQuery(params)}`
    );
}

export function blockUser(id: number) {

    return request<AdminUser>(
        `/api/admin/users/${id}/block`,
        {
            method: "PATCH"
        }
    );
}

export function unblockUser(id: number) {

    return request<AdminUser>(
        `/api/admin/users/${id}/unblock`,
        {
            method: "PATCH"
        }
    );
}


// RESTAURANT OWNER APIs

export function getOwners(
    params: ListParams<AccountStatus> = {}
) {
    return request<PageResponse<AdminOwner>>(
        `/api/admin/owners?${buildQuery(params)}`
    );
}

export function blockOwner(id: number) {

    return request<AdminOwner>(
        `/api/admin/owners/${id}/block`,
        {
            method: "PATCH"
        }
    );
}

export function unblockOwner(id: number) {

    return request<AdminOwner>(
        `/api/admin/owners/${id}/unblock`,
        {
            method: "PATCH"
        }
    );
}