<template>
  <InfoCard class="user-card" :title="user.username" :rows="rows" @click="emit('edit', user)">
    <template #corner>
      <button v-if="canDelete" class="delete-btn" aria-label="Delete user" @click.stop="emit('remove', user)">
        &times;
      </button>
    </template>
  </InfoCard>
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

// крестик у тех, кто редактирует всех; себя удалить нельзя
const canDelete = computed(
  () => !!currentUser.value?.canManageUsers && props.user.username !== currentUser.value.username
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

<style scoped lang="scss">
.user-card {
  cursor: pointer;
}

.delete-btn {
  position: absolute;
  top: 0.4rem;
  right: 0.5rem;
  background: none;
  border: none;
  font-size: 1.4rem;
  line-height: 1;
  color: #a0aec0;
  cursor: pointer;

  &:hover {
    color: #e53e3e;
  }
}
</style>
