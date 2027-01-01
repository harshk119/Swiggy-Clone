const BASE_URL = import.meta.env.VITE_API_URL;

export class ApiError extends Error {
  status: number;

  constructor(message: string, status: number) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

export async function request<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const token = localStorage.getItem("staffToken");

  const headers = new Headers(options.headers);

  headers.set("Content-Type", "application/json");

  const isLoginRequest = path === "/api/auth/staff/login";
  const isRegisterRequest = path === "/api/auth/owner/register";

  if (token && !isLoginRequest && !isRegisterRequest) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    const error = await response.json().catch(() => null);

    if (response.status === 401 && !isLoginRequest && !isRegisterRequest) {
      // Read role before clearing storage
      const role = localStorage.getItem("staffRole");

      localStorage.removeItem("staffToken");
      localStorage.removeItem("staffRole");
      localStorage.removeItem("staffName");

      window.location.replace(
        role === "OWNER" ? "/owner/login" : "/staff/login",
      );
    }

    throw new ApiError(
      error?.message || `Request failed: ${response.status}`,
      response.status,
    );
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}
