<template>
  <PageLayout title="Task board" :creating="creating || !!editing" @create="openModal">
    <template v-if="user">
      <NoRolePanel v-if="!user.role" />
      <TaskStatusPanel
        v-for="status in user.availableStatuses"
        :key="status"
        :status="status"
        :open="openStatus === status"
        @toggle="toggle(status)"
        @edit="edit"
      />
    </template>
  </PageLayout>

  <TaskModal v-if="creating || editing" :task="editing ?? undefined" @cancel="closeModal" @saved="onSaved" />
</template>

<script setup lang="ts">
import PageLayout from '@/layout/PageLayout.vue'
import NoRolePanel from '@/tasks/NoRolePanel.vue'
import TaskModal from '@/tasks/TaskModal.vue'
import TaskStatusPanel from '@/tasks/TaskStatusPanel.vue'
import { useTaskBoard } from '@/tasks/controller'

const { user, creating, editing, openStatus, toggle, openModal, edit, closeModal, onSaved } = useTaskBoard()
</script>
