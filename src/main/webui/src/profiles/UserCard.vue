<template>
  <div class="user-card" @click="emit('edit', user)">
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
import type { User } from '@/types'

const props = defineProps<{ user: User }>()
const emit = defineEmits<{ edit: [user: User] }>()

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

  h3 {
    margin: 0 0 0.25rem;
    font-size: 1.1rem;
    color: #2d3748;
  }
}

.fields {
  color: #4a5568;
}

.field-row {
  display: flex;
  gap: 0.4rem;

  dt {
    font-weight: 600;
    color: #2d3748;
  }

  dd {
    margin: 0;
    overflow-wrap: anywhere;
  }
}
</style>
