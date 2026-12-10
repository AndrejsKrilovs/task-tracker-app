<template>
  <div class="info-card">
    <slot name="corner" />
    <h3>{{ title }}</h3>
    <dl class="fields">
      <div v-for="row in filledRows" :key="row.label" class="field-row">
        <dt>{{ row.label }}:</dt>
        <dd>{{ row.value }}</dd>
      </div>
    </dl>
    <slot />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
/** Карточка «заголовок + подписанные значения», общая для профилей и задач. */
const props = defineProps<{ title: string; rows: { label: string; value?: string }[] }>()

// пустые и отсутствующие значения не показываются
const filledRows = computed(() => props.rows.filter((row) => row.value?.trim()))
</script>

<style scoped lang="scss">
.info-card {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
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
    // длинные значения (описание задачи) обрезаются тремя строками
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}
</style>
