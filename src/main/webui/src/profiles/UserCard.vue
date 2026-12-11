<template>
  <InfoCard
    :title="user.username"
    :rows="rows"
    :removable="canDelete"
    remove-label="Delete user"
    @open="emit('edit', user)"
    @remove="emit('remove', user)"
  />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import InfoCard from '@/components/InfoCard.vue'
import { formatDate } from '@/format'
import { roleOptions } from '@/profiles/roles'
import { currentUser } from '@/session'
import type { User } from '@/types'

const props = defineProps<{ user: User }>()
const emit = defineEmits<{ edit: [user: User]; remove: [user: User] }>()

// крестик только у тех, кто может удалять пользователей; себя удалить нельзя
const canDelete = computed(
  () => !!currentUser.value?.canDeleteUsers && props.user.username !== currentUser.value.username
)

// подписи и порядок как в JSON ответа /users
const rows = computed(() => [
  { label: 'Name', value: props.user.name },
  { label: 'Surname', value: props.user.surname },
  { label: 'Email', value: props.user.email },
  { label: 'Role', value: roleOptions[props.user.role ?? ''] },
  { label: 'Created', value: formatDate(props.user.createdAt) },
  { label: 'Last login', value: formatDate(props.user.lastLoginAt) }
])
</script>
