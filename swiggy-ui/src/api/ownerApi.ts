import { request, ApiError } from "./client";
import { adminLogin } from "./adminApi";

import type { LoginResponse, Role } from "../types/admin";

import type {
  OwnerRestaurant,
  RestaurantForm,
  MenuItem,
  MenuItemForm,
  Category,
} from "../types/owner";

// OWNER REGISTRATION

export interface OwnerRegisterForm {
  name: string;
  email: string;
  phone: string;
  password: string;
}

export function ownerRegister(form: OwnerRegisterForm) {
  return request<LoginResponse>("/api/auth/owner/register", {
    method: "POST",
    body: JSON.stringify(form),
  });
}

// STAFF LOGIN (ADMIN / OWNER)

export function staffLogin(email: string, password: string, role: Role) {
  return adminLogin(email, password, role);
}

// RESTAURANT APIs

export async function getMyRestaurant(): Promise<OwnerRestaurant | null> {
  try {
    return await request<OwnerRestaurant>("/api/owner/restaurant");
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      return null;
    }

    throw error;
  }
}

export function createRestaurant(form: RestaurantForm) {
  return request<OwnerRestaurant>("/api/owner/restaurant", {
    method: "POST",
    body: JSON.stringify(form),
  });
}

export function updateRestaurant(form: RestaurantForm) {
  return request<OwnerRestaurant>("/api/owner/restaurant", {
    method: "PUT",
    body: JSON.stringify(form),
  });
}

export function setRestaurantOpen(open: boolean) {
  return request<OwnerRestaurant>("/api/owner/restaurant/open", {
    method: "PATCH",
    body: JSON.stringify({ open }),
  });
}

// MENU APIs

export function getMenu() {
  return request<MenuItem[]>("/api/owner/menu");
}

export function createMenuItem(form: MenuItemForm) {
  return request<MenuItem>("/api/owner/menu", {
    method: "POST",
    body: JSON.stringify(form),
  });
}

export function updateMenuItem(id: number, form: MenuItemForm) {
  return request<MenuItem>(`/api/owner/menu/${id}`, {
    method: "PUT",
    body: JSON.stringify(form),
  });
}

export function setItemAvailability(id: number, available: boolean) {
  return request<MenuItem>(`/api/owner/menu/${id}/availability`, {
    method: "PATCH",
    body: JSON.stringify({ available }),
  });
}

// CATEGORY APIs

export function getCategories() {
  return request<Category[]>("/api/owner/categories");
}
