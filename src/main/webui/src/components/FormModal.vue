<template>
  <Teleport to="body">
    <div class="modal-overlay">
      <div class="submit-task-form">
        <h2 class="form-title">{{ title }}</h2>

        <form class="form-content" @submit.prevent="emit('submit')">
          <slot />

          <div class="btn-group">
            <button v-if="!hideSubmit" class="main-btn" type="submit" :disabled="submitDisabled">
              {{ submitLabel }}
            </button>
            <button class="main-btn" type="button" @click="emit('cancel')">Cancel</button>
          </div>
        </form>
      </div>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
defineProps<{ title: string; submitLabel: string; submitDisabled?: boolean; hideSubmit?: boolean }>()
const emit = defineEmits<{ submit: []; cancel: [] }>()
</script>

<style scoped lang="scss">
.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  z-index: 999;
  overflow-y: auto;
}

.submit-task-form {
  background: #fff;
  padding: 2rem;
  border-radius: 14px;
  width: 100%;
  max-width: 500px;
  max-height: calc(100dvh - 2rem);
  box-sizing: border-box;
  overflow-y: auto;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
}

.form-content :deep(.item-select) {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;

  &:focus {
    outline: none;
    border-color: #4299e1;
    box-shadow: 0 0 0 2px rgba(66, 153, 225, 0.25);
  }
}

.form-title {
  font-size: 1.6rem;
  font-weight: 600;
  margin-bottom: 1rem;
  text-align: center;
}

.form-content {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.btn-group {
  display: flex;
  gap: 1rem;
  margin-top: 1rem;

  button {
    flex: 1;
    padding: 0.75rem;
    border-radius: 8px;
    border: none;
    cursor: pointer;
    color: white;
    font-weight: 600;
    font-size: 1rem;
    transition: background 0.2s ease;

    &:hover {
      background-color: #3182ce;
    }
  }
}

@media (max-width: 480px) {
  .submit-task-form {
    padding: 1.25rem;
    border-radius: 12px;
    max-width: 95%;
    max-height: calc(100dvh - 1.5rem);
  }

  .form-title {
    font-size: 1.35rem;
    margin-bottom: 0.8rem;
  }
}

@media (min-width: 1440px) {
  .submit-task-form {
    max-width: 550px;
    padding: 2.2rem;
  }

  .form-title {
    font-size: 1.75rem;
  }
}
</style>
