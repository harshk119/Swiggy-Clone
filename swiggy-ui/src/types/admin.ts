export type Role = "ADMIN" | "OWNER" | "PARTNER" | "CUSTOMER";

export type ApprovalStatus =
    | "PENDING"
    | "APPROVED"
    | "REJECTED"
    | "BLOCKED";

export type AccountStatus = "ACTIVE" | "BLOCKED";

export interface LoginResponse {
    token: string;
    role: Role;
    name: string;
}

export interface PageResponse<T> {
    items: T[];
    page: number;
    size: number;
    totalItems: number;
    totalPages: number;
}

export interface AdminRestaurant {
    restaurantId: number;
    name: string;
    description: string | null;
    fssaiLicense: string;
    cuisine: string | null;
    avgPrepTimeMins: number;
    costForTwo: number | null;
    imageUrl: string | null;
    ownerId: number;
    ownerName: string;
    city: string | null;
    approvalStatus: ApprovalStatus;
    rejectionReason: string | null;
    open: boolean;
    createdAt: string;
}

export interface Partner {
    partnerId: number;
    name: string;
    email: string;
    phone: string;
    vehicleNumber: string;
    status: AccountStatus;
    available: boolean;
    createdAt: string;
}

export interface AdminUser {
    userId: number;
    name: string;
    email: string | null;
    phone: string;
    phoneVerified: boolean;
    status: AccountStatus;
    createdAt: string;
    updatedAt: string;
}

export interface AdminOwner {
    ownerId: number;
    name: string;
    email: string;
    phone: string;
    status: AccountStatus;
    restaurantId: number | null;
    restaurantName: string | null;
    restaurantApprovalStatus: ApprovalStatus | null;
    createdAt: string;
}

export interface PartnerCreateRequest {
    name: string;
    email: string;
    phone: string;
    vehicleNumber: string;
    password: string;
}

export interface PartnerUpdateRequest {
    name: string;
    email: string;
    phone: string;
    vehicleNumber: string;
}