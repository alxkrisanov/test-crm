import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import client from "./client";
import type {
  Contact,
  Company,
  Deal,
  Task,
  DashboardStats,
} from "../types";

// --- Dashboard ---
export function useDashboardStats() {
  return useQuery<DashboardStats>({
    queryKey: ["dashboard"],
    queryFn: () => client.get("/dashboard/stats").then((r) => r.data),
  });
}

// --- Contacts ---
export function useContacts() {
  return useQuery<Contact[]>({
    queryKey: ["contacts"],
    queryFn: () => client.get("/contacts").then((r) => r.data),
  });
}

export function useContact(id: number) {
  return useQuery<Contact>({
    queryKey: ["contacts", id],
    queryFn: () => client.get(`/contacts/${id}`).then((r) => r.data),
  });
}

export function useCreateContact() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<Contact>) =>
      client.post("/contacts", data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["contacts"] }),
  });
}

export function useUpdateContact(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<Contact>) =>
      client.put(`/contacts/${id}`, data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["contacts"] }),
  });
}

export function useDeleteContact() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => client.delete(`/contacts/${id}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["contacts"] }),
  });
}

// --- Companies ---
export function useCompanies() {
  return useQuery<Company[]>({
    queryKey: ["companies"],
    queryFn: () => client.get("/companies").then((r) => r.data),
  });
}

export function useCompany(id: number) {
  return useQuery<Company>({
    queryKey: ["companies", id],
    queryFn: () => client.get(`/companies/${id}`).then((r) => r.data),
  });
}

export function useCreateCompany() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<Company>) =>
      client.post("/companies", data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["companies"] }),
  });
}

export function useUpdateCompany(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<Company>) =>
      client.put(`/companies/${id}`, data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["companies"] }),
  });
}

export function useDeleteCompany() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => client.delete(`/companies/${id}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["companies"] }),
  });
}

// --- Deals ---
export function useDeals() {
  return useQuery<Deal[]>({
    queryKey: ["deals"],
    queryFn: () => client.get("/deals").then((r) => r.data),
  });
}

export function useDeal(id: number) {
  return useQuery<Deal>({
    queryKey: ["deals", id],
    queryFn: () => client.get(`/deals/${id}`).then((r) => r.data),
  });
}

export function useCreateDeal() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<Deal>) =>
      client.post("/deals", data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["deals"] }),
  });
}

export function useUpdateDeal(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<Deal>) =>
      client.put(`/deals/${id}`, data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["deals"] }),
  });
}

export function useDeleteDeal() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => client.delete(`/deals/${id}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["deals"] }),
  });
}

export function useMoveDealStage() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ deal, stage }: { deal: Deal; stage: Deal["stage"] }) =>
      client.put(`/deals/${deal.id}`, { ...deal, stage }).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["deals"] }),
  });
}

// --- Tasks ---
export function useTasks() {
  return useQuery<Task[]>({
    queryKey: ["tasks"],
    queryFn: () => client.get("/tasks").then((r) => r.data),
  });
}

export function useTask(id: number) {
  return useQuery<Task>({
    queryKey: ["tasks", id],
    queryFn: () => client.get(`/tasks/${id}`).then((r) => r.data),
  });
}

export function useCreateTask() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<Task>) =>
      client.post("/tasks", data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["tasks"] }),
  });
}

export function useUpdateTask(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<Task>) =>
      client.put(`/tasks/${id}`, data).then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["tasks"] }),
  });
}

export function useDeleteTask() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => client.delete(`/tasks/${id}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["tasks"] }),
  });
}

export function useToggleTask() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (task: Task) =>
      client
        .put(`/tasks/${task.id}`, { ...task, completed: !task.completed })
        .then((r) => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["tasks"] }),
  });
}
