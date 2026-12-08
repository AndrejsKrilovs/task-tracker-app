<template>
  <div class="register-container">
    <form class="profile-form" @submit.prevent="submit">
      <h2 class="form-title">Create account</h2>

      <Notice v-if="errors.error" type="error">{{ errors.error }}</Notice>
      <Notice v-if="notice" type="ok">{{ notice }}</Notice>

      <Field v-for="field in registerFields" :key="field.key" :label="field.label" :error="errors[field.key]">
        <input
          v-model="form[field.key]"
          :name="field.key"
          :type="field.type ?? 'text'"
          :autocomplete="field.autocomplete"
          :maxlength="field.maxlength"
        />
      </Field>

      <div class="form-group">
        <button class="submit-btn" type="submit" :disabled="busy">Register</button>
      </div>
      <RouterLink to="/login" custom v-slot="{ navigate }">
        <button type="button" class="submit-btn" @click="navigate">Login</button>
      </RouterLink>
    </form>
  </div>
</template>

<script setup lang="ts">
import Field from '@/components/Field.vue'
import Notice from '@/components/Notice.vue'
import { registerFields } from './fields'
import { useRegisterForm } from './controller'

const { form, notice, busy, errors, submit } = useRegisterForm()
</script>

<style scoped lang="scss">
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(145deg, #f0f4f8, #d9e2ec);
  padding: 1rem;
}

.profile-form {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.form-title {
  font-size: 1.75rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  text-align: center;
  color: #1a202c;
}

.submit-btn {
  background-color: #4299e1;
  color: white;
  padding: 0.75rem;
  width: 100%;
  font-weight: 600;
  font-size: 1rem;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;

  &:hover:not(:disabled) {
    background-color: #3182ce;
  }

  &:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }
}
</style>
