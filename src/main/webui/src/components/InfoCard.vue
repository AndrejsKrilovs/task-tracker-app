<template>
  <div class="info-card" @click="emit('open')">
    <button v-if="removable" class="remove-btn" type="button" :aria-label="removeLabel" @click.stop="emit('remove')">
      &times;
    </button>
    <h3>{{ title }}</h3>
    <dl class="fields">
      <div v-for="row in rows" :key="row.label" class="field-row">
        <dt>{{ row.label }}:</dt>
        <dd :class="{ empty: !row.value?.trim() }">{{ row.value?.trim() || '-' }}</dd>
      </div>
    </dl>
    <slot />
  </div>
</template>

<script setup lang="ts">
/**
 * Базовая карточка «заголовок + подписанные значения» для профилей и задач.
 * Клик по карточке и крестик удаления отдаются наружу событиями; пустые значения показываются как «-».
 */
defineProps<{
  title: string
  rows: { label: string; value?: string }[]
  removable?: boolean
  removeLabel?: string
}>()
const emit = defineEmits<{ open: []; remove: [] }>()
</script>

<style scoped lang="scss">
.info-card {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: box-shadow 0.15s;
  position: relative;
  cursor: pointer;
  width: max-content;
  min-width: 230px;
  max-width: 100%;

  &:hover {
    box-shadow: 0 3px 8px rgba(0, 0, 0, 0.15);
  }

  h3 {
    margin: 0 0 0.5rem;
    padding-bottom: 0.4rem;
    border-bottom: 1px solid #e2e8f0;
    font-size: 1.1rem;
    color: #2d3748;
    overflow-wrap: anywhere;
  }
}

.remove-btn {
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
    // длинные значения (описание задачи) обрезаются тремя строками
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;

    &.empty {
      color: #a0aec0;
    }
  }
}
</style>
