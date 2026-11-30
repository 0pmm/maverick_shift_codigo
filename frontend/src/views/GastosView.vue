<template>
  <div>
    <div class="page-header">
      <div>
        <h1>Gastos</h1>
        <p>Despesas da estética (luz, aluguel, produtos...). Entram no relatório financeiro.</p>
      </div>
      <button class="btn btn-primary" @click="openForm()"><AppIcon name="plus" /> Registrar gasto</button>
    </div>

    <div class="card">
      <div class="toolbar">
        <div class="field inline">
          <label for="gs-inicio">De</label>
          <input id="gs-inicio" v-model="inicio" type="date" class="input" />
        </div>
        <div class="field inline">
          <label for="gs-fim">Até</label>
          <input id="gs-fim" v-model="fim" type="date" class="input" />
        </div>
        <button class="btn btn-sm" @click="setMes">Este mês</button>
        <button v-if="inicio || fim" class="btn btn-sm btn-ghost" @click="inicio = fim = ''">Limpar</button>
      </div>
      <div class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>Data</th>
              <th>Categoria</th>
              <th>Descrição</th>
              <th class="num">Valor</th>
              <th class="actions">Ações</th>
            </tr>
          </thead>
          <tbody>
            <TableState
              :colspan="5"
              :loading="list.loading.value"
              :error="list.error.value"
              :empty="!list.items.value.length"
              empty-text="Nenhum gasto encontrado."
              icon="money"
              @retry="list.reload"
            />
            <template v-if="!list.loading.value">
              <tr v-for="g in list.items.value" :key="g.id">
                <td>{{ formatDate(g.data) }}</td>
                <td><strong>{{ g.categoria }}</strong></td>
                <td>{{ g.descricao || '—' }}</td>
                <td class="num"><strong>{{ formatMoney(g.valor) }}</strong></td>
                <td class="actions">
                  <button class="btn btn-sm" @click="openForm(g)"><AppIcon name="edit" :size="15" /> Editar</button>
                  <button class="btn btn-sm btn-danger" @click="remove(g)"><AppIcon name="trash" :size="15" /></button>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="list.page.value"
        :total-pages="list.totalPages.value"
        :total-elements="list.totalElements.value"
        @change="list.load"
      />
    </div>

    <GastoFormModal :open="formOpen" :gasto="editando" @close="formOpen = false" @saved="onSaved" />
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { gastosApi } from '@/api'
import { useUiStore } from '@/stores/ui'
import { usePagedList } from '@/composables/usePagedList'
import { deleteErrorMessage } from '@/utils/errors'
import { firstDayOfMonth, formatDate, formatMoney, lastDayOfMonth } from '@/utils/format'
import AppIcon from '@/components/AppIcon.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import TableState from '@/components/TableState.vue'
import GastoFormModal from './gastos/GastoFormModal.vue'

const ui = useUiStore()
const inicio = ref('')
const fim = ref('')
const formOpen = ref(false)
const editando = ref(null)

const list = usePagedList((params) =>
  inicio.value && fim.value
    ? gastosApi.listarPorPeriodo(inicio.value, fim.value, params)
    : gastosApi.listar(params)
)
watch([inicio, fim], ([i, f]) => {
  if ((i && f) || (!i && !f)) list.reset()
})
onMounted(() => list.load())

function setMes() {
  inicio.value = firstDayOfMonth()
  fim.value = lastDayOfMonth()
}

function openForm(gasto = null) {
  editando.value = gasto
  formOpen.value = true
}

function onSaved() {
  formOpen.value = false
  list.reload()
}

async function remove(gasto) {
  const ok = await ui.confirm({
    title: 'Excluir gasto',
    message: `Excluir o gasto "${gasto.categoria}" de ${formatMoney(gasto.valor)}?`,
    confirmText: 'Excluir',
    danger: true
  })
  if (!ok) return
  try {
    await gastosApi.excluir(gasto.id)
    ui.success('Gasto excluído.')
    list.reload()
  } catch (e) {
    ui.error(deleteErrorMessage(e, 'gasto'))
  }
}
</script>
