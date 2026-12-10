<template>
  <PageLayout title="Task board" :creating="creating" @create="openModal">
    <template v-if="user">
      <NoRolePanel v-if="!user.role" />
      <TaskStatusPanel
        v-for="status in user.availableStatuses"
        :key="status"
        :status="status"
        :open="openStatus === status"
        @toggle="toggle(status)"
      />
    </template>
  </PageLayout>

  <TaskModal v-if="creating" @cancel="creating = false" @created="onCreated" />
</template>

<script setup lang="ts">
import PageLayout from '@/layout/PageLayout.vue'
import NoRolePanel from '@/tasks/NoRolePanel.vue'
import TaskModal from '@/tasks/TaskModal.vue'
import TaskStatusPanel from '@/tasks/TaskStatusPanel.vue'
import { useTaskBoard } from '@/tasks/controller'

const { user, creating, openStatus, toggle, openModal, onCreated } = useTaskBoard()
</script>
