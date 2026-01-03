// Type definitions for the application
export interface UserRole {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'MEMBER';
  active: boolean;
  createdAt: string;
}

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'MEMBER';
  active: boolean;
  createdAt: string;
}

export interface UserDTO {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'MEMBER';
  active: boolean;
  createdAt: string;
}

export interface ChoreStatus {
  status: 'PENDING' | 'COMPLETED' | 'OVERDUE';
}

export interface Chore {
  id: number;
  title: string;
  description?: string;
  dueDateTime: string;
  status: 'PENDING' | 'COMPLETED' | 'OVERDUE';
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  assignee: UserDTO;
  createdBy: UserDTO;
  recurrenceType?: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'CUSTOM' | null;
  recurrenceInterval?: number | null;
  recurrenceDays?: string | null;
  recurrenceEndDate?: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface AuthResponse {
  token: string;
  user: UserDTO;
}

export interface ChoreFormData {
  title: string;
  description?: string;
  dueDateTime: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  assigneeId: number;
  createdById: number;
  recurrenceType?: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'CUSTOM' | null;
  recurrenceInterval?: number | null;
  recurrenceDays?: string;
  recurrenceEndDate?: string | null;
}

export interface ApiError {
  error?: string;
  message?: string;
  status?: number;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  role?: 'ADMIN' | 'MEMBER';
}
