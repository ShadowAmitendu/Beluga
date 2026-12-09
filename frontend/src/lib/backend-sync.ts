import { apiFetch } from '@/lib/api-client'
import type { AccountStatus, CareerRole, UserRole } from '@/types/common'
import type {
  ProviderCourse,
  ProviderProfile,
  Trainer,
} from '@/types/provider'
import type {
  StudentCertificate,
  StudentCoupon,
  StudentEnrollment,
  StudentProfile,
  StudentProject,
  StudentResume,
} from '@/types/student'
import {
  saveProviderCourses,
  saveProviderProfile,
  saveProviderTrainers,
} from '@/features/provider/provider-store'
import {
  saveStudentCertificates,
  saveStudentCoupons,
  saveStudentEnrollments,
  saveStudentProfile,
  saveStudentProjects,
  saveStudentResumes,
  saveStudentSelectedRoleIds,
} from '@/features/student/student-store'
import type { DashboardRoleKey } from '@/routes/route-registry'
import { ROUTES } from '@/routes/route-registry'

export interface AuthUserDto {
  id: string
  email: string
  role: UserRole
  status: AccountStatus
  displayName: string
}

export interface AuthResponse {
  user: AuthUserDto
  accessToken: string | null
  message: string
}

export interface RegisterPayload {
  email: string
  password: string
  role: Extract<UserRole, 'STUDENT' | 'COURSE_PROVIDER'>
  fullName: string
}

const AUTH_USER_STORAGE_KEY = 'beluga-auth-user-v1'

export function mapBackendRoleToPortal(role: UserRole): {
  roleKey: DashboardRoleKey
  route: string
  portalName: string
} {
  switch (role) {
    case 'ADMIN':
      return {
        roleKey: 'admin',
        route: ROUTES.admin.dashboard,
        portalName: 'Admin Dashboard',
      }
    case 'COURSE_PROVIDER':
      return {
        roleKey: 'provider',
        route: ROUTES.provider.dashboard,
        portalName: 'Provider Dashboard',
      }
    case 'STUDENT':
    default:
      return {
        roleKey: 'student',
        route: ROUTES.student.dashboard,
        portalName: 'Student Dashboard',
      }
  }
}

export function getStoredAuthUser(): AuthUserDto | null {
  try {
    const raw = localStorage.getItem(AUTH_USER_STORAGE_KEY)
    return raw ? (JSON.parse(raw) as AuthUserDto) : null
  } catch {
    return null
  }
}

function storeAuthUser(user: AuthUserDto | null): void {
  try {
    if (user) {
      localStorage.setItem(AUTH_USER_STORAGE_KEY, JSON.stringify(user))
    } else {
      localStorage.removeItem(AUTH_USER_STORAGE_KEY)
    }
  } catch {
    // Ignore storage errors
  }
}

export async function loginWithBackend(
  email: string,
  password: string,
): Promise<AuthResponse> {
  const res = await apiFetch<AuthResponse>('/api/v1/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
    skipAuthRefresh: true,
  })
  storeAuthUser(res.user)
  await hydrateRoleDataFromBackend(res.user).catch(() => {})
  return res
}

export async function registerWithBackend(
  payload: RegisterPayload,
): Promise<AuthResponse> {
  const res = await apiFetch<AuthResponse>('/api/v1/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
    skipAuthRefresh: true,
  })
  if (res.user.status === 'ACTIVE') {
    storeAuthUser(res.user)
    await hydrateRoleDataFromBackend(res.user).catch(() => {})
  }
  return res
}

export async function logoutFromBackend(): Promise<void> {
  try {
    await apiFetch<void>('/api/v1/auth/logout', { method: 'POST' })
  } catch {
    // Ignore errors if already logged out
  } finally {
    storeAuthUser(null)
  }
}

export async function hydrateSessionFromBackend(): Promise<AuthUserDto | null> {
  try {
    const user = await apiFetch<AuthUserDto>('/api/v1/auth/me')
    storeAuthUser(user)
    await hydrateRoleDataFromBackend(user)
    return user
  } catch {
    return null
  }
}

async function hydrateRoleDataFromBackend(user: AuthUserDto): Promise<void> {
  if (user.role === 'STUDENT') {
    const [
      profile,
      enrollments,
      certificates,
      projects,
      resumes,
      coupons,
      roles,
    ] = await Promise.all([
      apiFetch<StudentProfile>('/api/v1/me/profile'),
      apiFetch<StudentEnrollment[]>('/api/v1/me/enrollments'),
      apiFetch<StudentCertificate[]>('/api/v1/me/certificates'),
      apiFetch<StudentProject[]>('/api/v1/me/projects'),
      apiFetch<StudentResume[]>('/api/v1/me/resumes'),
      apiFetch<StudentCoupon[]>('/api/v1/me/coupons'),
      apiFetch<CareerRole[]>('/api/v1/me/roles'),
    ])
    saveStudentProfile(profile)
    saveStudentEnrollments(enrollments)
    saveStudentCertificates(certificates)
    saveStudentProjects(projects)
    saveStudentResumes(resumes)
    saveStudentCoupons(coupons)
    saveStudentSelectedRoleIds(roles.map((r) => r.id))
  } else if (user.role === 'COURSE_PROVIDER') {
    const [profile, courses, trainers] = await Promise.all([
      apiFetch<ProviderProfile>('/api/v1/me/profile'),
      apiFetch<ProviderCourse[]>('/api/v1/me/courses'),
      apiFetch<Trainer[]>('/api/v1/me/trainers'),
    ])
    saveProviderProfile(profile)
    saveProviderCourses(courses)
    saveProviderTrainers(trainers)
  }
}
