const BASE_URL = import.meta.env.VITE_API_URL;

export async function request<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const token = localStorage.getItem("staffToken");

  const headers = new Headers(options.headers);

  headers.set("Content-Type", "application/json");

  const isLoginRequest = path === "/api/auth/staff/login";

  if (token && !isLoginRequest) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    const error = await response.json().catch(() => null);

    if (response.status === 401 && !isLoginRequest) {
      localStorage.removeItem("staffToken");
      localStorage.removeItem("staffRole");
      localStorage.removeItem("staffName");

      window.location.replace("/staff/login");
    }

    throw new Error(error?.message || `Request failed: ${response.status}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}
