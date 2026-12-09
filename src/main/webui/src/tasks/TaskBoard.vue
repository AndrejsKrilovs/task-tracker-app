<template>
  <PageLayout title="Task board" :creating="creating" @create="creating = true">
    <template v-if="user">
      <NoRolePanel v-if="!user.role" />
      <TaskStatusPanel v-for="status in user.availableStatuses" :key="status" :status="status" />
    </template>
  </PageLayout>

  <TaskModal v-if="creating" @cancel="creating = false" @created="creating = false" />
</template>

<script setup lang="ts">
import { ref } from 'vue'
import PageLayout from '@/layout/PageLayout.vue'
import { currentUser as user } from '@/session'
import NoRolePanel from '@/tasks/NoRolePanel.vue'
import TaskModal from '@/tasks/TaskModal.vue'
import TaskStatusPanel from '@/tasks/TaskStatusPanel.vue'

const creating = ref(false)
</script>
