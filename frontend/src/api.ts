export type DemoUser = { userKey: string; label: string };
export type User = {
  employeeId: string;
  employeeNumber: string;
  name: string;
  roleKey: string;
};
export type Notice = {
  id: number;
  lateDate: string;
  employeeId: string;
  employeeNumber: string;
  employeeName: string;
  departmentName: string;
  teamName: string;
  scheduledTime: string;
  actualTime: string | null;
  reasonCategory: string;
  reasonDetail: string | null;
  routeName: string | null;
  remarks: string | null;
  createdAt: string;
};
export type NoticeInput = {
  lateDate: string;
  scheduledTime: string;
  actualTime?: string;
  reasonCategory: string;
  reasonDetail?: string;
  routeName?: string;
  remarks?: string;
};
export type NoticeFilter = {
  from?: string;
  to?: string;
  employee?: string;
  route?: string;
  reason?: string;
};

let csrfToken = "";

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  if (init.body) headers.set("Content-Type", "application/json");
  if (init.method && init.method !== "GET") headers.set("X-CSRF-TOKEN", csrfToken);
  const response = await fetch(path, { ...init, headers, credentials: "same-origin" });
  if (!response.ok) {
    const body = await response.json().catch(() => null) as { message?: string } | null;
    throw new Error(body?.message ?? `リクエストに失敗しました (${response.status})`);
  }
  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export async function initializeCsrf(): Promise<void> {
  const data = await request<{ token: string }>("/api/auth/csrf");
  csrfToken = data.token;
}

export const api = {
  demoUsers: () => request<DemoUser[]>("/api/auth/demo-users"),
  me: () => request<User>("/api/auth/me"),
  login: (userKey: string) => request<User>("/api/auth/demo-login", {
    method: "POST",
    body: JSON.stringify({ userKey }),
  }),
  logout: async () => {
    await request<void>("/api/auth/logout", { method: "POST" });
    await initializeCsrf();
  },
  notices: (filter: NoticeFilter) => {
    const params = new URLSearchParams();
    Object.entries(filter).forEach(([key, value]) => {
      if (value) params.set(key, value);
    });
    const query = params.toString();
    return request<Notice[]>(`/api/attendance-notices${query ? `?${query}` : ""}`);
  },
  createNotice: (input: NoticeInput) => request<Notice>("/api/attendance-notices", {
    method: "POST",
    body: JSON.stringify(input),
  }),
  exportNotices: async (filter: NoticeFilter) => {
    const params = new URLSearchParams();
    Object.entries(filter).forEach(([key, value]) => {
      if (value) params.set(key, value);
    });
    const response = await fetch(`/api/attendance-notices/export?${params}`, {
      credentials: "same-origin",
    });
    if (!response.ok) throw new Error("ファイル出力に失敗しました");
    const url = URL.createObjectURL(await response.blob());
    const link = document.createElement("a");
    link.href = url;
    link.download = "attendance-notices.csv";
    link.click();
    URL.revokeObjectURL(url);
  },
};
