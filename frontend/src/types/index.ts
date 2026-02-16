export interface Company {
  id: number;
  name: string;
  domain: string;
  industry: string;
  address: string;
  created_at: string;
  updated_at: string;
}

export interface Contact {
  id: number;
  name: string;
  email: string;
  phone: string;
  company_id: number | null;
  company?: Company;
  notes: string;
  created_at: string;
  updated_at: string;
}

export type DealStage =
  | "lead"
  | "qualified"
  | "proposal"
  | "negotiation"
  | "won"
  | "lost";

export interface Deal {
  id: number;
  title: string;
  value: number;
  currency: string;
  stage: DealStage;
  contact_id: number | null;
  contact?: Contact;
  company_id: number | null;
  company?: Company;
  expected_close_date: string | null;
  created_at: string;
  updated_at: string;
}

export interface Task {
  id: number;
  title: string;
  description: string;
  due_date: string | null;
  completed: boolean;
  deal_id: number | null;
  deal?: Deal;
  contact_id: number | null;
  contact?: Contact;
  created_at: string;
  updated_at: string;
}

export interface DashboardStats {
  total_contacts: number;
  total_companies: number;
  total_deals: number;
  total_tasks: number;
  open_tasks: number;
  total_deal_value: number;
  deals_by_stage: { stage: string; count: number; value: number }[];
}
