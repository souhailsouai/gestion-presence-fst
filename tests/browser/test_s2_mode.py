import unittest
from fst_shell_harness import Harness

class S2Mode(unittest.TestCase):
    """À partir du 12/12/2026 le site est au S2 : rien du S1 dans le menu."""
    def test_menu_au_s2(self):
        h=Harness(1280,900,today='2026-12-13');self.addCleanup(h.close);h.login_fixture()
        h.page.wait_for_timeout(600)
        nav=h.page.evaluate("[...document.querySelectorAll('#fst-sidebar-nav [data-tab]')].filter(b=>b.offsetWidth).map(b=>b.dataset.tab+'='+b.textContent.trim())")
        self.assertIn('semestres=Semestre 2 (S2)',nav)
        self.assertFalse(any(x.startswith('presence-lpc3') or x.startswith('planning-v16') for x in nav),nav)
        h.page.evaluate("switchTab('semestres')");h.page.wait_for_timeout(200)
        self.assertEqual(h.page.evaluate("document.getElementById('fst-page-title').textContent"),'Semestre 2 (S2)')
        self.assertEqual(h.errors,[])

    def test_intervenants_s2_dans_administration(self):
        h=Harness(1280,900,today='2026-12-30');self.addCleanup(h.close);h.login_fixture()
        D='00000000-0000-4000-8000-000000000001'
        h.page.evaluate('''D=>{Object.assign(__fstTest.tables,{profiles:[{id:'p1',full_name:'Dr. Un',account_state:'active',role:'teacher',deleted_at:null},{id:'p2',full_name:'Dr. Deux',account_state:'active',role:'teacher',deleted_at:null}],
          v33_s2_class_slots:[{space_id:D,class_name:'MPI1-A',weekday:1,start_time:'13:45:00',end_time:'16:45:00',active:true}],v33_s2_manipulations:[{space_id:D,code:'M1',active:true}],
          v33_s2_day_teachers:[{space_id:D,weekday:1,teacher_id:'p1'}]});V46S1Archives.apply();switchTab('administration');}''',D)
        h.page.wait_for_timeout(900)
        card=h.page.locator('#v59-intervenants')
        self.assertIn('Configuration des intervenants — S2',card.inner_text());self.assertIn('Lundi 1 intervenant',card.inner_text())
        self.assertEqual(card.locator('input:checked').count(),1)
        self.assertFalse(h.page.locator('#v21-intervenants-config').is_visible(),'S1 : seulement dans les archives')
        self.assertIn('13:45 - 16:45',h.page.locator('#admin-timetable-table').inner_text())
        h.page.evaluate("switchTab('enseignants')");h.page.wait_for_timeout(700)
        t=h.page.locator('#enseignants').inner_text()
        self.assertIn('manipulation à définir',t);self.assertNotIn('/18',t)
        self.assertEqual(h.errors,[])

if __name__=='__main__':unittest.main()
