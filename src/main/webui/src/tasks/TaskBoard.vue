<template>
  <PageLayout title="Task board">
    <template v-if="user">
      <NoRolePanel v-if="!user.role" />
      <TaskStatusPanel v-for="status in user.availableStatuses" :key="status" :status="status" />
    </template>
  </PageLayout>
</template>

<script setup lang="ts">
import PageLayout from '@/layout/PageLayout.vue'
import { currentUser as user } from '@/session'
import NoRolePanel from '@/tasks/NoRolePanel.vue'
import TaskStatusPanel from '@/tasks/TaskStatusPanel.vue'
</script>
