<template>
  <BaseModal :open="open" :title="gasto ? 'Editar gasto' : 'Registrar gasto'" @close="$emit('close')">
    <form id="gasto-form" class="form-grid" novalidate @submit.prevent="save">
      <FormField v-slot="{ id, invalid }" label="Categoria" required :error="errors.categoria">
        <input
          :id="id"
          v-model="form.categoria"
          class="input"
          :class="{ 'has-error': invalid }"
          maxlength="50"
          list="gasto-categorias"
          placeholder="Luz"
        />
        <datalist id="gasto-categorias">
          <option v-for="c in CATEGORIAS" :key="c" :value="c" />
        </datalist>
      </FormField>
      <FormField v-slot="{ id, invalid }" label="Valor (R$)" required :error="errors.valor">
        <input :id="id" v-model.number="form.valor" type="number" min="0.01" step="0.01" class="input" :class="{ 'has-error': invalid }" />
      </FormField>
      <FormField v-slot="{ id, invalid }" label="Data do pagamento" :error="errors.data" hint="Não pode ser no futuro.">
        <input :id="id" v-model="form.data" type="date" class="input" :class="{ 'has-error': invalid }" :max="hoje" />
      </FormField>
      <FormField v-slot="{ id, invalid }" label="Descrição" full :error="errors.descricao">
        <input :id="id" v-model="form.descricao" class="input" :class="{ 'has-error': invalid }" maxlength="255" placeholder="Conta de luz de novembro" />
      </FormField>
    </form>
    <template #footer>
      <button class="btn" @click="$emit('close')">Cancelar</button>
      <button class="btn btn-primary" form="gasto-form" :disabled="saving">
        {{ saving ? 'Salvando...' : 'Salvar' }}
      </button>
    </template>
  </BaseModal>
</template>

<script setup>
import { ref, watch } from 'vue'
import { gastosApi } from '@/api'
import { useUiStore } from '@/stores/ui'
import { errorMessage, fieldErrors } from '@/utils/errors'
import { toIsoDate } from '@/utils/format'
import BaseModal from '@/components/BaseModal.vue'
import FormField from '@/components/FormField.vue'

// sugestoes comuns; o campo aceita qualquer texto
const CATEGORIAS = ['Luz', 'Água', 'Aluguel', 'Internet', 'Produtos', 'Salários', 'Impostos', 'Outros']

const props = defineProps({
  open: { type: Boolean, default: false },
  gasto: { type: Object, default: null }
})
const emit = defineEmits(['close', 'saved'])

const ui = useUiStore()
const saving = ref(false)
const errors = ref({})
const hoje = ref('')
const form = ref({})

watch(
  () => props.open,
  (open) => {
    if (!open) return
    const g = props.gasto
    hoje.value = toIsoDate()
    form.value = {
      categoria: g?.categoria ?? '',
      valor: g?.valor ?? null,
      data: g?.data ?? hoje.value,
      descricao: g?.descricao ?? ''
    }
    errors.value = {}
  }
)

function validate() {
  const e = {}
  if (!form.value.categoria.trim()) e.categoria = 'Informe a categoria.'
  if (typeof form.value.valor !== 'number' || form.value.valor <= 0) e.valor = 'O valor deve ser maior que zero.'
  if (form.value.data && form.value.data > toIsoDate()) e.data = 'A data não pode ser no futuro.'
  errors.value = e
  return Object.keys(e).length === 0
}

async function save() {
  if (!validate()) return
  saving.value = true
  const body = {
    categoria: form.value.categoria.trim(),
    valor: form.value.valor,
    data: form.value.data || null,
    descricao: form.value.descricao.trim() || null
  }
  try {
    if (props.gasto) {
      await gastosApi.atualizar(props.gasto.id, body)
      ui.success('Gasto atualizado.')
    } else {
      await gastosApi.criar(body)
      ui.success('Despesa registrada no caixa.')
    }
    emit('saved')
  } catch (e) {
    errors.value = fieldErrors(e)
    ui.error(errorMessage(e))
  } finally {
    saving.value = false
  }
}
</script>
