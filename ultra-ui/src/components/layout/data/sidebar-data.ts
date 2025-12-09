import {
  Construction,
  LayoutDashboard,
  Monitor,
  Bug,
  ListTodo,
  FileX,
  HelpCircle,
  Lock,
  Bell,
  Package,
  Palette,
  ServerOff,
  Settings,
  Wrench,
  UserCog,
  UserX,
  Users,
  MessagesSquare,
  ShieldCheck,
  AudioWaveform,
  Command,
  GalleryVerticalEnd,
} from 'lucide-react'
import { ClerkLogo } from '@/assets/clerk-logo'
import { type SidebarData } from '../types'

export const sidebarData: SidebarData = {
  user: {
    name: 'satnaing',
    email: 'satnaingdev@gmail.com',
    avatar: '/avatars/shadcn.jpg',
  },
  teams: [
    {
      name: 'Shadcn Admin',
      logo: Command,
      plan: 'Vite + ShadcnUI',
    },
    {
      name: 'Acme Inc',
      logo: GalleryVerticalEnd,
      plan: 'Enterprise',
    },
    {
      name: 'Acme Corp.',
      logo: AudioWaveform,
      plan: 'Startup',
    },
  ],
  navGroups: [
    {
      title: 'menu.general',
      items: [
        {
          title: 'menu.dashboard',
          url: '/',
          icon: LayoutDashboard,
        },
        {
          title: 'menu.tasks',
          url: '/tasks',
          icon: ListTodo,
        },
        {
          title: 'menu.apps',
          url: '/apps',
          icon: Package,
        },
        {
          title: 'menu.chats',
          url: '/chats',
          badge: '3',
          icon: MessagesSquare,
        },
        {
          title: 'menu.users',
          url: '/users',
          icon: Users,
        },
        {
          title: 'menu.securedByClerk',
          icon: ClerkLogo,
          items: [
            {
              title: 'menu.signIn',
              url: '/clerk/sign-in',
            },
            {
              title: 'menu.signUp',
              url: '/clerk/sign-up',
            },
            {
              title: 'menu.userManagement',
              url: '/clerk/user-management',
            },
          ],
        },
      ],
    },
    {
      title: 'menu.pages',
      items: [
        {
          title: 'menu.auth',
          icon: ShieldCheck,
          items: [
            {
              title: 'menu.signIn',
              url: '/sign-in',
            },
            {
              title: 'menu.signIn2Col',
              url: '/sign-in-2',
            },
            {
              title: 'menu.signUp',
              url: '/sign-up',
            },
            {
              title: 'menu.forgotPassword',
              url: '/forgot-password',
            },
            {
              title: 'menu.otp',
              url: '/otp',
            },
          ],
        },
        {
          title: 'menu.errors',
          icon: Bug,
          items: [
            {
              title: 'menu.unauthorized',
              url: '/errors/unauthorized',
              icon: Lock,
            },
            {
              title: 'menu.forbidden',
              url: '/errors/forbidden',
              icon: UserX,
            },
            {
              title: 'menu.notFound',
              url: '/errors/not-found',
              icon: FileX,
            },
            {
              title: 'menu.internalServerError',
              url: '/errors/internal-server-error',
              icon: ServerOff,
            },
            {
              title: 'menu.maintenanceError',
              url: '/errors/maintenance-error',
              icon: Construction,
            },
          ],
        },
      ],
    },
    {
      title: 'menu.other',
      items: [
        {
          title: 'menu.settings',
          icon: Settings,
          items: [
            {
              title: 'menu.profile',
              url: '/settings',
              icon: UserCog,
            },
            {
              title: 'menu.account',
              url: '/settings/account',
              icon: Wrench,
            },
            {
              title: 'menu.appearance',
              url: '/settings/appearance',
              icon: Palette,
            },
            {
              title: 'menu.notifications',
              url: '/settings/notifications',
              icon: Bell,
            },
            {
              title: 'menu.display',
              url: '/settings/display',
              icon: Monitor,
            },
          ],
        },
        {
          title: 'menu.helpCenter',
          url: '/help-center',
          icon: HelpCircle,
        },
      ],
    },
  ],
}
