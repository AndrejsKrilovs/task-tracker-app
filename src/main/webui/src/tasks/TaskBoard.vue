<template>
  <PageLayout title="Task board" :creating="creating" @create="openModal">
    <template v-if="user">
      <NoRolePanel v-if="!user.role" />
      <TaskStatusPanel
        v-for="status in user.availableStatuses"
        :key="status"
        :status="status"
        :collapse-signal="collapseSignal"
      />
    </template>
  </PageLayout>

  <TaskModal v-if="creating" @cancel="creating = false" @created="onCreated" />
</template>

<script setup lang="ts">
import { ref } from 'vue'
import PageLayout from '@/layout/PageLayout.vue'
import { showNotice } from '@/notice'
import { currentUser as user } from '@/session'
import NoRolePanel from '@/tasks/NoRolePanel.vue'
import TaskModal from '@/tasks/TaskModal.vue'
import TaskStatusPanel from '@/tasks/TaskStatusPanel.vue'

const creating = ref(false)
const collapseSignal = ref(0)

const onCreated = () => {
  creating.value = false
  showNotice('Task created')
}

const openModal = () => {
  creating.value = true
  collapseSignal.value++
}
</script>
