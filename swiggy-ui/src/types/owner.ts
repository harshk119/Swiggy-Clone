import type { ApprovalStatus } from "./admin";

export interface OwnerRestaurant {
  restaurantId: number;
  name: string;
  description: string | null;
  fssaiLicense: string;
  avgPrepTimeMins: number;
  costForTwo: number | null;
  imageUrl: string | null;
  cuisine: string | null;
  approvalStatus: ApprovalStatus;
  rejectionReason: string | null;
  open: boolean;

  street: string;
  city: string;
  state: string;
  pincode: string;
  latitude: number | null;
  longitude: number | null;
}

export interface RestaurantForm {
  name: string;
  description: string | null;
  fssaiLicense: string;
  avgPrepTimeMins: number;
  costForTwo: number | null;
  imageUrl: string | null;
  cuisine: string | null;

  street: string;
  city: string;
  state: string;
  pincode: string;
  latitude?: number | null;
  longitude?: number | null;
}

export interface MenuItem {
  menuItemId: number;
  restaurantId: number;
  categoryId: number;
  categoryName: string;
  name: string;
  description: string | null;
  price: number;
  imageUrl: string | null;
  vegetarian: boolean;
  available: boolean;
}

export interface MenuItemForm {
  categoryId: number;
  name: string;
  description: string | null;
  price: number;
  imageUrl: string | null;
  vegetarian: boolean;
}

export interface Category {
  categoryId: number;
  categoryName: string;
  description: string | null;
}
