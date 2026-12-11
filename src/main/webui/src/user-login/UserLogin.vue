<template>
  <div class="login-container">
    <form class="login-form" @submit.prevent="submit">
      <h2 class="form-title">Welcome form</h2>

      <Notice v-if="sessionExpired" type="error">Session expired, please sign in again</Notice>
      <Notice v-if="errors.error" type="error">{{ errors.error }}</Notice>

      <Field v-for="field in loginFields" :key="field.key" :label="field.label" :error="errors[field.key]">
        <input
          v-model="form[field.key]"
          :name="field.key"
          :type="field.type ?? 'text'"
          :autocomplete="field.autocomplete"
          :maxlength="field.maxlength"
        />
      </Field>

      <div class="form-group">
        <button class="submit-btn" type="submit" :disabled="busy">Login</button>
      </div>
      <RouterLink to="/register" custom v-slot="{ navigate }">
        <button type="button" class="submit-btn" @click="navigate">Register</button>
      </RouterLink>
    </form>
  </div>
</template>

<script setup lang="ts">
import Field from '@/components/Field.vue'
import Notice from '@/components/Notice.vue'
import { loginFields } from '@/user-login/fields'
import { useLoginForm } from '@/user-login/controller'

const { form, busy, errors, submit, sessionExpired } = useLoginForm()
</script>

<style scoped lang="scss">
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(145deg, #f0f4f8, #d9e2ec);
  padding: 1rem;
}

.login-form {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
  transition: all 0.3s ease;

  input {
    padding: 0.75rem;
  }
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
  padding: 0.85rem;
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

@media (max-width: 480px) {
  .login-form {
    padding: 1.5rem;
    max-width: 90%;

    input {
      font-size: 0.95rem;
      padding: 0.6rem;
    }
  }

  .form-title {
    font-size: 1.5rem;
  }

  .submit-btn {
    font-size: 0.95rem;
    padding: 0.7rem;
  }
}

@media (max-width: 768px) {
  .login-form {
    padding: 1.75rem;
    max-width: 370px;
  }

  .form-title {
    font-size: 1.6rem;
  }
}

@media (min-width: 1440px) {
  .login-form {
    max-width: 450px;
  }
}
</style>
