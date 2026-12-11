<template>
  <FormModal
    :title="`Edit ${user.username}`"
    submit-label="Save"
    :submit-disabled="busy || !isChanged"
    @submit="submit"
    @cancel="emit('cancel')"
  >
    <Notice v-if="errors.error" type="error">{{ errors.error }}</Notice>

    <Field v-for="field in userFields" :key="field.key" :label="field.label" :error="errors[field.key]">
      <input
        v-model="form[field.key]"
        :name="field.key"
        :type="field.type ?? 'text'"
        :autocomplete="field.autocomplete"
        :maxlength="field.maxlength"
      />
    </Field>

    <Field label="Role" :error="errors.role">
      <select v-model="form.role" class="item-select" :disabled="!currentUser?.canManageUsers">
        <option v-for="(label, value) in roleOptions" :key="value" :value="value">
          {{ label }}
        </option>
      </select>
    </Field>
  </FormModal>
</template>

<script setup lang="ts">
import Field from '@/components/Field.vue'
import FormModal from '@/components/FormModal.vue'
import Notice from '@/components/Notice.vue'
import { useUserForm } from '@/profiles/controller'
import { userFields } from '@/profiles/fields'
import { roleOptions } from '@/profiles/roles'
import { currentUser } from '@/session'
import type { User } from '@/types'

const props = defineProps<{ user: User }>()
const emit = defineEmits<{ cancel: []; saved: [user: User] }>()

const { form, busy, errors, isChanged, submit } = useUserForm(props.user, (updated) => emit('saved', updated))
</script>
