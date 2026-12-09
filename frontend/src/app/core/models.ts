export type AccessType = 'PUBLIC' | 'PAID' | 'PRIVATE';
export type EnrollableType = 'COURSE' | 'SESSION';
export type EnrollmentStatus = 'PENDING' | 'ACTIVE' | 'EXPIRED' | 'CANCELLED';
export type ContentType = 'VIDEO' | 'EXERCISE' | 'DOCUMENT';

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

export interface CourseDto {
  id: string;
  title: string;
  slug: string;
  description: string | null;
  accessType: AccessType;
  price: number | null;
  currency: string | null;
  thumbnailUrl: string | null;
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

/** A lesson in the course playlist, enriched for the current viewer. */
export interface LessonDto {
  id: string;
  title: string;
  description: string | null;
  contentType: ContentType;
  sequenceOrder: number;
  durationSeconds: number | null;
  accessType: AccessType;
  publishAt: string | null;
  released: boolean;
  accessible: boolean;
  completed: boolean;
  completedAt: string | null;
  lastPositionSeconds: number | null;
}

export interface CourseProgressDto {
  courseId: string;
  courseTitle: string;
  thumbnailUrl: string | null;
  totalLessons: number;
  completedLessons: number;
  percent: number;
  completed: boolean;
  nextLessonId: string | null;
  lastActivityAt: string | null;
}

export interface CourseOutlineDto {
  course: CourseDto;
  enrolled: boolean;
  enrollmentStatus: EnrollmentStatus | null;
  lessons: LessonDto[];
  /** null when browsing anonymously. */
  progress: CourseProgressDto | null;
}

export interface LessonProgressDto {
  lessonId: string;
  completed: boolean;
  completedAt: string | null;
  lastPositionSeconds: number | null;
  course: CourseProgressDto;
}

export interface SignedPlaybackToken {
  manifestUrl: string;
  token: string;
  expiresAt: string;
  contentType: string;
}
