export default [
  {
    url: '/sys/setting/dictTree/all/leaf',
    type: 'get',
    response: _ => {
      return [{
        'typeCode': 'task_notice',
        'childCodes': [{
          'id': '44105566401231504',
          'code': 'TN01',
          'name': '邮件',
          'parentId': '44105471358302864',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '44105635263314576',
          'code': 'TN02',
          'name': '融讯通',
          'parentId': '44105471358302864',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }, {
          'id': '44105691299216016',
          'code': 'TN03',
          'name': 'skype',
          'parentId': '44105471358302864',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '3',
          'status': true
        }]
      }, {
        'typeCode': 'task_error_policy',
        'childCodes': [{
          'id': '44106105658702480',
          'code': 'TE01',
          'name': '立即重新执行',
          'parentId': '44106011534326416',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '44106177544878736',
          'code': 'TE02',
          'name': '下次执行',
          'parentId': '44106011534326416',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }, {
        'typeCode': 'task_group',
        'childCodes': [{
          'id': '86468670514007888',
          'code': 'TG01',
          'name': '系统任务',
          'parentId': '44106283937594000',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '86468670518202192',
          'code': 'TG02',
          'name': '报表任务',
          'parentId': '44106283937594000',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }, {
        'typeCode': 'form_status',
        'childCodes': [{
          'id': '76260399073462448',
          'code': 'FS01',
          'name': '草稿',
          'parentId': '68736259844373136',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '76260399077656752',
          'code': 'FS02',
          'name': '已提交',
          'parentId': '68736259844373136',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }, {
          'id': '76260399077656753',
          'code': 'FS03',
          'name': '审批中',
          'parentId': '68736259844373136',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '3',
          'status': true
        }, {
          'id': '76260399081851056',
          'code': 'FS04',
          'name': '已完成',
          'parentId': '68736259844373136',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '4',
          'status': true
        }, {
          'id': '76260399081851057',
          'code': 'FS05',
          'name': '已退回',
          'parentId': '68736259844373136',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '5',
          'status': true
        }, {
          'id': '76260399090239664',
          'code': 'FS06',
          'name': '已终止',
          'parentId': '68736259844373136',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '6',
          'status': true
        }]
      }, {
        'typeCode': 'project_status',
        'childCodes': [{
          'id': '69117854480759440',
          'code': 'PS01',
          'name': '政策性',
          'parentId': '69117854518508176',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '69117854484953744',
          'code': 'PS02',
          'name': '商业化',
          'parentId': '69117854518508176',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }, {
          'id': '69117854484953745',
          'code': 'PS03',
          'name': '委托',
          'parentId': '69117854518508176',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '3',
          'status': true
        }, {
          'id': '240874933833533248',
          'code': 'PS04',
          'name': '测试项目型1类',
          'parentId': '69117854518508176',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '4',
          'status': true
        }, {
          'id': '240875054927284032',
          'code': 'PS05',
          'name': '测试项目类型4',
          'parentId': '69117854518508176',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '5',
          'status': true
        }]
      }, {
        'typeCode': 'vocation_type',
        'childCodes': [{
          'id': '91098345190295296',
          'code': 'VT02',
          'name': '化工',
          'parentId': '69118659279616657',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }, {
          'id': '91098345202878208',
          'code': 'VT03',
          'name': '计算机',
          'parentId': '69118659279616657',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '3',
          'status': true
        }, {
          'id': '91098345211266816',
          'code': 'VT04',
          'name': '金融',
          'parentId': '69118659279616657',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '4',
          'status': true
        }, {
          'id': '256002040083351360',
          'code': 'VT0101',
          'name': '房地产1',
          'parentId': '91098345014134528',
          'typeCode': null,
          'level': 3,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }]
      }, {
        'typeCode': 'project_authority',
        'childCodes': [{
          'id': '69118993263655568',
          'code': 'PA01',
          'name': '总部项目',
          'parentId': '69118993276238480',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': false
        }, {
          'id': '69118993263655569',
          'code': 'PA02',
          'name': '分公司项目',
          'parentId': '69118993276238480',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }, {
        'typeCode': 'whether_flag',
        'childCodes': [{
          'id': '69119543271127696',
          'code': 'WF01',
          'name': '是',
          'parentId': '69119543279516304',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '69119543275322000',
          'code': 'WF02',
          'name': '否',
          'parentId': '69119543279516304',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }, {
        'typeCode': 'data_status',
        'childCodes': [{
          'id': '74089178713949952',
          'code': '0',
          'name': '启用',
          'parentId': '74089178718144256',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '74089178713949953',
          'code': '1',
          'name': '停用',
          'parentId': '74089178718144256',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }, {
        'typeCode': 'currency_type',
        'childCodes': [{
          'id': '87227590211929856',
          'code': 'CT01',
          'name': '人民币',
          'parentId': '87227590270650112',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '87227590220318464',
          'code': 'CT02',
          'name': '美元',
          'parentId': '87227590270650112',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }, {
          'id': '87227590224512768',
          'code': 'CT03',
          'name': '港币',
          'parentId': '87227590270650112',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '3',
          'status': true
        }]
      }, {
        'typeCode': 'workflow_detail_status',
        'childCodes': [{
          'id': '152090600843347328',
          'code': 'WD01',
          'name': '已办理',
          'parentId': '152090505712338304',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '0',
          'status': true
        }, {
          'id': '152090703477966208',
          'code': 'WD02',
          'name': '未办理',
          'parentId': '152090505712338304',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '215762910615570272',
          'code': 'WD03',
          'name': '办理中',
          'parentId': '152090505712338304',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }, {
        'typeCode': 'workflow_operator_code',
        'childCodes': [{
          'id': '186039341442795264',
          'code': 'REJECT_PRE',
          'name': '退回上一步',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '186039397264787200',
          'code': 'REJECT_FIRST',
          'name': '退回第一步',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }, {
          'id': '186039459369846528',
          'code': 'REJECT_SPECIFIC',
          'name': '退回指定节点',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '3',
          'status': true
        }, {
          'id': '186039567259928320',
          'code': 'REBACK',
          'name': '取回',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '4',
          'status': true
        }, {
          'id': '186039643600455424',
          'code': 'COMPLETED',
          'name': '下一步',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '5',
          'status': true
        }, {
          'id': '186039702014527232',
          'code': 'TERMINATE',
          'name': '终止流程',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '6',
          'status': true
        }, {
          'id': '186039786986931968',
          'code': 'BACK_TO_REJECT',
          'name': '提交回退人',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '7',
          'status': true
        }, {
          'id': '186039842980890368',
          'code': 'DELEGATE',
          'name': '转办',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '8',
          'status': true
        }, {
          'id': '186039910756648704',
          'code': 'ADDSIGN',
          'name': '加签',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '9',
          'status': true
        }, {
          'id': '186040302815020800',
          'code': 'DELSIGN',
          'name': '减签',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '10',
          'status': true
        }, {
          'id': '186040385434420992',
          'code': 'CONSOLE_JUMP',
          'name': '控制台干预',
          'parentId': '186039213705266944',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '11',
          'status': true
        }]
      }, {
        'typeCode': 'sys_remind_type',
        'childCodes': [{
          'id': '187133627869562624',
          'code': 'RT01',
          'name': '邮件',
          'parentId': '187133539873064704',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '187133690607961856',
          'code': 'RT02',
          'name': '融讯通',
          'parentId': '187133539873064704',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }, {
          'id': '187133752335533824',
          'code': 'RT03',
          'name': '短信',
          'parentId': '187133539873064704',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '3',
          'status': true
        }]
      }, {
        'typeCode': 'sys_remind_status',
        'childCodes': [{
          'id': '187133932581553920',
          'code': 'RS01',
          'name': '发送成功',
          'parentId': '187133859671967488',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '187133987199780608',
          'code': 'RS02',
          'name': '发送失败',
          'parentId': '187133859671967488',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }, {
        'typeCode': 'role_userRange',
        'childCodes': [{
          'id': '210347927517890368',
          'code': 'RU01',
          'name': '全集团',
          'parentId': '210347809385318208',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }]
      }, {
        'typeCode': 'instance_state',
        'childCodes': [{
          'id': '216581686017704545',
          'code': 'RUNNING',
          'name': '运行中',
          'parentId': '216581592577000032',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '216581970529927776',
          'code': 'COMPLETE',
          'name': '已完成',
          'parentId': '216581592577000032',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }, {
          'id': '216582047180833376',
          'code': 'TERMINATE',
          'name': '已终止',
          'parentId': '216581592577000032',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '3',
          'status': true
        }]
      }, {
        'typeCode': 'notice_type',
        'childCodes': [{
          'id': '271272035323277824',
          'code': 'public',
          'name': '公开',
          'parentId': '271271897611694592',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '271272111684776448',
          'code': 'private',
          'name': '私密',
          'parentId': '271271897611694592',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }, {
        'typeCode': 'project_type',
        'childCodes': [{
          'id': '280002610007738176',
          'code': 'PT01',
          'name': '商业化项目',
          'parentId': '280002470043813696',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '1',
          'status': true
        }, {
          'id': '280003955330746176',
          'code': 'PT02',
          'name': '委托项目',
          'parentId': '280002470043813696',
          'typeCode': null,
          'level': 2,
          'leaf': true,
          'sortOrder': '2',
          'status': true
        }]
      }]
    }
  },
  {
    url: '/sys/setting/dictTree/findByParentCode',
    type: 'get',
    response: _ => {
      return [
        {
          'typeCode': 'vocation_type/VT01',
          'childCodes': [
            {
              'id': '256002040083351360',
              'code': 'VT0101',
              'name': '房地产1',
              'parentId': '91098345014134528',
              'typeCode': null,
              'level': 3,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            }]
        },
        {
          'typeCode': 'workflow_detail_status',
          'childCodes': [
            {
              'id': '152090600843347328',
              'code': 'WD01',
              'name': '已办理',
              'parentId': '152090505712338304',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '0',
              'status': true
            },
            {
              'id': '152090703477966208',
              'code': 'WD02',
              'name': '未办理',
              'parentId': '152090505712338304',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '215762910615570272',
              'code': 'WD03',
              'name': '办理中',
              'parentId': '152090505712338304',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'sys_remind_type',
          'childCodes': [
            {
              'id': '187133627869562624',
              'code': 'RT01',
              'name': '邮件',
              'parentId': '187133539873064704',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '187133690607961856',
              'code': 'RT02',
              'name': '融讯通',
              'parentId': '187133539873064704',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            },
            {
              'id': '187133752335533824',
              'code': 'RT03',
              'name': '短信',
              'parentId': '187133539873064704',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '3',
              'status': true
            }]
        },
        {
          'typeCode': 'workflow_operator_code',
          'childCodes': [
            {
              'id': '186039341442795264',
              'code': 'REJECT_PRE',
              'name': '退回上一步',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '186039397264787200',
              'code': 'REJECT_FIRST',
              'name': '退回第一步',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            },
            {
              'id': '186039459369846528',
              'code': 'REJECT_SPECIFIC',
              'name': '退回指定节点',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '3',
              'status': true
            },
            {
              'id': '186039567259928320',
              'code': 'REBACK',
              'name': '取回',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '4',
              'status': true
            },
            {
              'id': '186039643600455424',
              'code': 'COMPLETED',
              'name': '下一步',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '5',
              'status': true
            },
            {
              'id': '186039702014527232',
              'code': 'TERMINATE',
              'name': '终止流程',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '6',
              'status': true
            },
            {
              'id': '186039786986931968',
              'code': 'BACK_TO_REJECT',
              'name': '提交回退人',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '7',
              'status': true
            },
            {
              'id': '186039842980890368',
              'code': 'DELEGATE',
              'name': '转办',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '8',
              'status': true
            },
            {
              'id': '186039910756648704',
              'code': 'ADDSIGN',
              'name': '加签',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '9',
              'status': true
            },
            {
              'id': '186040302815020800',
              'code': 'DELSIGN',
              'name': '减签',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '10',
              'status': true
            },
            {
              'id': '186040385434420992',
              'code': 'CONSOLE_JUMP',
              'name': '控制台干预',
              'parentId': '186039213705266944',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '11',
              'status': true
            }]
        },
        {
          'typeCode': 'sys_remind_status',
          'childCodes': [
            {
              'id': '187133932581553920',
              'code': 'RS01',
              'name': '发送成功',
              'parentId': '187133859671967488',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '187133987199780608',
              'code': 'RS02',
              'name': '发送失败',
              'parentId': '187133859671967488',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'notice_type',
          'childCodes': [
            {
              'id': '271272035323277824',
              'code': 'public',
              'name': '公开',
              'parentId': '271271897611694592',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '271272111684776448',
              'code': 'private',
              'name': '私密',
              'parentId': '271271897611694592',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'project_type',
          'childCodes': [
            {
              'id': '280002610007738176',
              'code': 'PT01',
              'name': '商业化项目',
              'parentId': '280002470043813696',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '280003955330746176',
              'code': 'PT02',
              'name': '委托项目',
              'parentId': '280002470043813696',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'role_userRange',
          'childCodes': [
            {
              'id': '210347927517890368',
              'code': 'RU01',
              'name': '全集团',
              'parentId': '210347809385318208',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '210348002470102848',
              'code': 'RU02',
              'name': '本机构',
              'parentId': '210347809385318208',
              'typeCode': null,
              'level': 2,
              'leaf': false,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'instance_state',
          'childCodes': [
            {
              'id': '216581686017704545',
              'code': 'RUNNING',
              'name': '运行中',
              'parentId': '216581592577000032',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '216581970529927776',
              'code': 'COMPLETE',
              'name': '已完成',
              'parentId': '216581592577000032',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            },
            {
              'id': '216582047180833376',
              'code': 'TERMINATE',
              'name': '已终止',
              'parentId': '216581592577000032',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '3',
              'status': true
            }]
        },
        {
          'typeCode': 'test_001',
          'childCodes': [
            {
              'id': '289786170532963184',
              'code': 'test_002',
              'name': '测试导入2',
              'parentId': '289784835771212656',
              'typeCode': null,
              'level': 1,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'test005',
          'childCodes': [
            {
              'id': '289787099743265648',
              'code': 'test006',
              'name': '手工新增2',
              'parentId': '289786863578784624',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1007',
              'status': true
            }]
        },
        {
          'typeCode': 'project_status',
          'childCodes': [
            {
              'id': '240874933833533248',
              'code': 'PS04',
              'name': '测试项目型1类',
              'parentId': '69117854518508176',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '4',
              'status': true
            },
            {
              'id': '240875054927284032',
              'code': 'PS05',
              'name': '测试项目类型4',
              'parentId': '69117854518508176',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '5',
              'status': true
            },
            {
              'id': '69117854480759440',
              'code': 'PS01',
              'name': '政策性',
              'parentId': '69117854518508176',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '69117854484953744',
              'code': 'PS02',
              'name': '商业化',
              'parentId': '69117854518508176',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            },
            {
              'id': '69117854484953745',
              'code': 'PS03',
              'name': '委托',
              'parentId': '69117854518508176',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '3',
              'status': true
            }]
        },
        {
          'typeCode': 'currency_type',
          'childCodes': [
            {
              'id': '87227590211929856',
              'code': 'CT01',
              'name': '人民币',
              'parentId': '87227590270650112',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '87227590220318464',
              'code': 'CT02',
              'name': '美元',
              'parentId': '87227590270650112',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            },
            {
              'id': '87227590224512768',
              'code': 'CT03',
              'name': '港币',
              'parentId': '87227590270650112',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '3',
              'status': true
            }]
        },
        {
          'typeCode': 'data_status',
          'childCodes': [
            {
              'id': '74089178713949952',
              'code': '0',
              'name': '启用',
              'parentId': '74089178718144256',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '74089178713949953',
              'code': '1',
              'name': '停用',
              'parentId': '74089178718144256',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'vocation_type',
          'childCodes': [
            {
              'id': '91098345014134528',
              'code': 'VT01',
              'name': '房地产',
              'parentId': '69118659279616657',
              'typeCode': null,
              'level': 2,
              'leaf': false,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '91098345190295296',
              'code': 'VT02',
              'name': '化工',
              'parentId': '69118659279616657',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            },
            {
              'id': '91098345202878208',
              'code': 'VT03',
              'name': '计算机',
              'parentId': '69118659279616657',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '3',
              'status': true
            },
            {
              'id': '91098345211266816',
              'code': 'VT04',
              'name': '金融',
              'parentId': '69118659279616657',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '4',
              'status': true
            }]
        },
        {
          'typeCode': 'task_group',
          'childCodes': [
            {
              'id': '86468670514007888',
              'code': 'TG01',
              'name': '系统任务',
              'parentId': '44106283937594000',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '86468670518202192',
              'code': 'TG02',
              'name': '报表任务',
              'parentId': '44106283937594000',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'task_error_policy',
          'childCodes': [
            {
              'id': '44106105658702480',
              'code': 'TE01',
              'name': '立即重新执行',
              'parentId': '44106011534326416',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '44106177544878736',
              'code': 'TE02',
              'name': '下次执行',
              'parentId': '44106011534326416',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'project_authority',
          'childCodes': [
            {
              'id': '69118993263655568',
              'code': 'PA01',
              'name': '总部项目',
              'parentId': '69118993276238480',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '69118993263655569',
              'code': 'PA02',
              'name': '分公司项目',
              'parentId': '69118993276238480',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'whether_flag',
          'childCodes': [
            {
              'id': '69119543271127696',
              'code': 'WF01',
              'name': '是',
              'parentId': '69119543279516304',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '69119543275322000',
              'code': 'WF02',
              'name': '否',
              'parentId': '69119543279516304',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            }]
        },
        {
          'typeCode': 'task_notice',
          'childCodes': [
            {
              'id': '44105566401231504',
              'code': 'TN01',
              'name': '邮件',
              'parentId': '44105471358302864',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '44105635263314576',
              'code': 'TN02',
              'name': '融讯通',
              'parentId': '44105471358302864',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '2',
              'status': true
            },
            {
              'id': '44105691299216016',
              'code': 'TN03',
              'name': 'skype',
              'parentId': '44105471358302864',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '3',
              'status': true
            }]
        },
        {
          'typeCode': 'form_status',
          'childCodes': [
            {
              'id': '76260399073462448',
              'code': 'FS01',
              'name': '草稿',
              'parentId': '68736259844373136',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '1',
              'status': true
            },
            {
              'id': '76260399077656753',
              'code': 'FS03',
              'name': '审批中',
              'parentId': '68736259844373136',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '3',
              'status': true
            },
            {
              'id': '76260399081851056',
              'code': 'FS04',
              'name': '已完成',
              'parentId': '68736259844373136',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '4',
              'status': true
            },
            {
              'id': '76260399081851057',
              'code': 'FS05',
              'name': '已退回',
              'parentId': '68736259844373136',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '5',
              'status': true
            },
            {
              'id': '76260399090239664',
              'code': 'FS06',
              'name': '已终止',
              'parentId': '68736259844373136',
              'typeCode': null,
              'level': 2,
              'leaf': true,
              'sortOrder': '6',
              'status': true
            }]
        }]
    }
  },
  {
    url: '/sys/setting/dictTree/getByTreeId',
    type: 'get',
    response: _ => {
      return {
        'id': '44105471358302864',
        'code': 'task_notice',
        'name': '定时任务通知策略',
        'parentId': null,
        'typeCode': null,
        'level': 1,
        'leaf': false,
        'sortOrder': '3',
        'status': true,
        'createUser': null,
        'gmtUpdate': '2018-12-25 16:04:11',
        'updateUser': '16438779744357218',
        'rootCode': null
      }
    }
  },
  {
    url: '/sys/setting/dictTree/saveEdit',
    type: 'post',
    response: _ => {
      return 'ok'
    }
  },
  {
    url: '/sys/setting/dictTree/add',
    type: 'post',
    response: _ => {
      return 'ok'
    }
  },
  {
    url: '/sys/setting/dictTree/updateStatusById',
    type: 'post',
    response: _ => {
      return 'ok'
    }
  },
  {
    url: '/sys/setting/dictTree/import',
    type: 'post',
    response: _ => {
      return 'ok'
    }
  },
  {
    url: '/sys/setting/dictTree/export',
    type: 'post',
    response: _ => {
      return 'ok'
    }
  }
]
