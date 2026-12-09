export type AccessType = 'PUBLIC' | 'PAID' | 'PRIVATE';
export type EnrollableType = 'COURSE' | 'SESSION';
export type EnrollmentStatus = 'PENDING' | 'ACTIVE' | 'EXPIRED' | 'CANCELLED';

export interface UserDto {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  roles: string[];
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInMinutes: number;
  user: UserDto;
}

export interface RegisterRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface ForgotPasswordRequest {
  email: string;
}

export interface ResetPasswordRequest {
  token: string;
  newPassword: string;
}

export interface CourseDto {
  id: string;
  title: string;
  slug: string;
  description: string | null;
  accessType: AccessType;
  price: number | null;
  currency: string | null;
  published: boolean;
  instructorId: string;
}

export interface FormationDto {
  id: string;
  title: string;
  description: string | null;
  accessType: AccessType;
  basePrice: number | null;
  currency: string | null;
  published: boolean;
  instructorId: string;
}

export interface PaymentInfo {
  id: string;
  status: string;
  amount: number;
  currency: string;
  clientSecret: string | null;
}

export interface EnrollmentDto {
  id: string;
  targetType: EnrollableType;
  targetId: string;
  status: EnrollmentStatus;
  enrolledAt: string | null;
  expiresAt: string | null;
  payment: PaymentInfo | null;
}
