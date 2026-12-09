<template>
  <div class="user-card" @click="emit('edit', user)">
    <button v-if="canDelete" class="delete-btn" aria-label="Delete user" @click.stop="emit('remove', user)">
      &times;
    </button>
    <h3>{{ user.username }}</h3>
    <dl class="fields">
      <div v-for="row in rows" :key="row.label" class="field-row">
        <dt>{{ row.label }}:</dt>
        <dd>{{ row.value }}</dd>
      </div>
    </dl>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { roleOptions } from '@/profiles/roles'
import { currentUser } from '@/session'
import type { User } from '@/types'

const props = defineProps<{ user: User }>()
const emit = defineEmits<{ edit: [user: User]; remove: [user: User] }>()

// крестик у тех, кто редактирует всех; себя удалить нельзя
const canDelete = computed(
  () => !!currentUser.value?.canManageUsers && props.user.username !== currentUser.value.username
)

const date = (value?: string) => (value ? new Date(value).toLocaleString() : '')

// подписи и порядок как в JSON ответа /users
const rows = computed(() => [
  { label: 'Name', value: props.user.name },
  { label: 'Surname', value: props.user.surname },
  { label: 'Email', value: props.user.email },
  { label: 'Role', value: roleOptions[props.user.role ?? ''] },
  { label: 'Created', value: date(props.user.createdAt) },
  { label: 'Last login', value: date(props.user.lastLoginAt) }
])
</script>

<style scoped lang="scss">
.user-card {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  position: relative;
  width: max-content;
  min-width: 230px;
  max-width: 100%;

  h3 {
    margin: 0 0 0.25rem;
    font-size: 1.1rem;
    color: #2d3748;
  }
}

.fields {
  display: grid;
  grid-template-columns: max-content 1fr;
  gap: 0.15rem 0.5rem;
  color: #4a5568;
}

// строки не оборачивают пару dt/dd, поэтому подписи и значения выровнены по колонкам
.field-row {
  display: contents;

  dt {
    font-weight: 600;
    color: #2d3748;
    white-space: nowrap;
  }

  dd {
    margin: 0;
    overflow-wrap: anywhere;
  }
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
