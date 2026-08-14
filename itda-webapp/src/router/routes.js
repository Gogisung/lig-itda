const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('src/pages/LoginPage.vue'),
    meta: { allowAnonymous: true },
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('src/pages/RegisterPage.vue'),
    meta: { allowAnonymous: true },
  },
  {
    path: '/',
    component: () => import('src/layouts/MainLayout.vue'),
    children: [
      { path: '', redirect: '/sharing' },
      { path: 'sharing', component: () => import('src/pages/sharing/ShareItemListPage.vue') },
      { path: 'sharing/new', component: () => import('src/pages/sharing/ShareItemFormPage.vue') },
      {
        path: 'sharing/my',
        component: () => import('src/pages/sharing/MySharingDashboardPage.vue'),
      },
      { path: 'sharing/:id', component: () => import('src/pages/sharing/ShareItemDetailPage.vue') },
      {
        path: 'sharing/:id/edit',
        component: () => import('src/pages/sharing/ShareItemFormPage.vue'),
      },
    ],
  },

  // Always leave this as last one
  {
    path: '/:catchAll(.*)*',
    component: () => import('src/pages/ErrorNotFound.vue'),
  },
]

export default routes
